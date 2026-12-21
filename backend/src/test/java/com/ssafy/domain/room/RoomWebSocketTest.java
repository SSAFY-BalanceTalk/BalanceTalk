package com.ssafy.domain.room;

import com.ssafy.domain.room.service.RoomService;
import com.ssafy.global.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:room_events;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.security.oauth2.client.registration.google.client-id=test",
        "spring.security.oauth2.client.registration.google.client-secret=test",
        "jwt.secret=room-events-integration-test-only-123456789",
        "app.frontend-url=http://localhost:5173"
})
@org.junit.jupiter.api.TestInstance(org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS)
class RoomWebSocketTest {
    @Value("${local.server.port}") int port;
    @Autowired JwtTokenProvider tokens;
    @Autowired JdbcTemplate db;
    @Autowired RoomService rooms;
    @Autowired SimpUserRegistry users;
    @Autowired org.springframework.transaction.PlatformTransactionManager manager;

    @BeforeAll
    void prepare() {
        db.execute("CREATE TABLE users(id BIGINT, nickname VARCHAR(20))");
        db.execute("INSERT INTO users VALUES (1,'host'),(2,'guest'),(3,'other')");
        db.execute("CREATE TABLE rooms(id BIGINT, status VARCHAR(20), closed_at TIMESTAMP)");
        db.execute("INSERT INTO rooms VALUES (7,'WAITING',NULL)");
        db.execute("CREATE TABLE room_members(room_id BIGINT, user_id BIGINT, seat_no INT, is_host BOOLEAN, is_ready BOOLEAN)");
        db.execute("INSERT INTO room_members VALUES (7,1,1,true,false),(7,2,2,false,false)");
    }

    private class Peer implements WebSocket.Listener, AutoCloseable {
        final BlockingQueue<String> frames = new LinkedBlockingQueue<>();
        final StringBuilder buffer = new StringBuilder();
        final WebSocket socket;

        @Override
        public void onError(WebSocket ws, Throwable error) {
            frames.add("CLIENT ERROR " + error);
        }

        Peer(String token) {
            socket = HttpClient.newHttpClient().newWebSocketBuilder().subprotocols("v12.stomp")
                    .buildAsync(URI.create("ws://localhost:" + port + "/ws"), this).join();
            send("CONNECT\naccept-version:1.2\nhost:localhost\nAuthorization:Bearer " + token);
        }

        void send(String frame) {
            socket.sendText(frame + "\n\n\0", true).join();
        }

        void subscribe(String path) throws Exception {
            assertTrue(next().startsWith("CONNECTED"));
            send("SUBSCRIBE\nid:room\ndestination:" + path);
        }

        @Override
        public CompletionStage<?> onBinary(WebSocket ws, java.nio.ByteBuffer data, boolean last) {
            return onText(ws, java.nio.charset.StandardCharsets.UTF_8.decode(data), last);
        }

        @Override
        public CompletionStage<?> onClose(WebSocket ws, int statusCode, String reason) {
            frames.add("CLOSED " + statusCode);
            return null;
        }

        void expectDenied() throws Exception {
            String response = next();
            assertTrue(response.startsWith("ERROR") || response.equals("CLOSED 1002"), response);
        }

        String next() throws Exception {
            String frame = frames.poll(4, TimeUnit.SECONDS);
            assertNotNull(frame);
            return frame;
        }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                frames.add(buffer.toString());
                buffer.setLength(0);
            }
            ws.request(1);
            return null;
        }

        @Override
        public void close() {
            socket.abort();
        }
    }

    private Peer member(long id) {
        return new Peer(tokens.createAccessToken(id, "USER"));
    }

    @Test
    void deliversCommittedUpdatesToBothMembersAndLobby() throws Exception {
        try (var host = member(1); var guest = member(2); var lobby = member(3)) {
            host.subscribe("/topic/rooms/7");
            guest.subscribe("/topic/rooms/7");
            lobby.subscribe("/topic/lobby");
            await().atMost(Duration.ofSeconds(4)).until(() -> users.findSubscriptions(s ->
                    s.getDestination().equals("/topic/rooms/7") || s.getDestination().equals("/topic/lobby")).size() == 3);
            new TransactionTemplate(manager).executeWithoutResult(tx -> {
                rooms.updateReady(1, 7, true);
                tx.setRollbackOnly();
            });
            assertNull(host.frames.poll(200, TimeUnit.MILLISECONDS));
            rooms.updateReady(1, 7, true);
            assertTrue(host.next().contains("ROOM_CHANGED"));
            assertTrue(guest.next().contains("ROOM_CHANGED"));
            assertTrue(lobby.frames.isEmpty());
            rooms.leaveRoom(2, 7);
            assertTrue(lobby.next().contains("LOBBY_CHANGED"));
        }
    }

    @Test
    void rejectsInvalidTokenAndUnauthorizedSubscriptionsAndSend() throws Exception {
        try (var invalid = new Peer("invalid"); var outsider = member(3); var wildcard = member(1); var sender = member(2)) {
            invalid.expectDenied();
            outsider.subscribe("/topic/rooms/7");
            outsider.expectDenied();
            wildcard.subscribe("/topic/rooms/*");
            wildcard.expectDenied();
            assertTrue(sender.next().startsWith("CONNECTED"));
            sender.send("SEND\ndestination:/topic/lobby");
            sender.expectDenied();
        }
    }
}
