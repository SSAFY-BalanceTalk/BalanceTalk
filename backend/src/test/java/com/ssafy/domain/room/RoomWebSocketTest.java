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
        "app.room.heartbeat-ms=150",
        "app.room.disconnect-grace=900ms",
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
        db.execute("CREATE TABLE room_members(id BIGINT AUTO_INCREMENT PRIMARY KEY, room_id BIGINT, user_id BIGINT, seat_no INT, is_host BOOLEAN, is_ready BOOLEAN)");
        db.execute("INSERT INTO room_members(room_id,user_id,seat_no,is_host,is_ready) VALUES (7,1,1,true,false),(7,2,2,false,false)");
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
            this(token, "0,0");
        }

        Peer(String token, String heartbeat) {
            socket = HttpClient.newHttpClient().newWebSocketBuilder().subprotocols("v12.stomp")
                    .buildAsync(URI.create("ws://localhost:" + port + "/ws"), this).join();
            send("CONNECT\naccept-version:1.2\nhost:localhost\nheart-beat:" + heartbeat + "\nAuthorization:Bearer " + token);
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

    private void waitingRoom(int roomId) {
        db.update("INSERT INTO users VALUES (?, 'owner'), (?, 'second')", roomId, roomId + 1);
        db.update("INSERT INTO rooms VALUES (?, 'WAITING', NULL)", roomId);
        db.update("""
                INSERT INTO room_members(room_id,user_id,seat_no,is_host,is_ready)
                VALUES (?,?,1,true,true),(?,?,2,false,true)
                """, roomId, roomId, roomId, roomId + 1);
    }

    private Peer connected(int roomId, int userId, int expected) throws Exception {
        Peer peer = member(userId);
        peer.subscribe("/topic/rooms/" + roomId);
        await().atMost(Duration.ofSeconds(3)).until(() -> users.findSubscriptions(s ->
                s.getDestination().equals("/topic/rooms/" + roomId)).size() == expected);
        return peer;
    }

    private int count(int roomId) {
        return db.queryForObject("SELECT COUNT(*) FROM room_members WHERE room_id=?", Integer.class, roomId);
    }

    @Test
    void lastHostTabTransfersOwnershipThenLastGuestClosesRoom() throws Exception {
        waitingRoom(20);
        try (var guest = connected(20, 21, 1); var host = connected(20, 20, 2)) {
            connected(20, 20, 3).close();
            await().during(Duration.ofMillis(1200)).atMost(Duration.ofSeconds(3)).until(() -> count(20) == 2);
            host.close();
            assertTrue(guest.next().contains("ROOM_CHANGED"));
            assertEquals(1, count(20));
            assertTrue(db.queryForObject("SELECT is_host AND NOT is_ready FROM room_members WHERE user_id=21", Boolean.class));
        }
        await().atMost(Duration.ofSeconds(4)).until(() -> count(20) == 0);
        assertEquals("CLOSED", db.queryForObject("SELECT status FROM rooms WHERE id=20", String.class));
    }

    @Test
    void missedHeartbeatsRemoveSilentGuest() throws Exception {
        waitingRoom(50);
        try (var silent = new Peer(tokens.createAccessToken(51L, "USER"), "150,0")) {
            silent.subscribe("/topic/rooms/50");
            await().atMost(Duration.ofSeconds(5)).until(() -> count(50) == 1);
            assertTrue(db.queryForObject("SELECT is_host AND NOT is_ready FROM room_members WHERE user_id=50", Boolean.class));
        }
    }

    @Test
    void refreshCancelsPendingDeparture() throws Exception {
        waitingRoom(30);
        connected(30, 31, 1).close();
        await().until(() -> users.getUser("31") == null);
        try (var replacement = connected(30, 31, 1)) {
            await().during(Duration.ofMillis(1200)).atMost(Duration.ofSeconds(3)).until(() -> count(30) == 2);
            rooms.updateReady(31, 30, false);
            assertTrue(replacement.next().contains("ROOM_CHANGED"));
        }
        await().atMost(Duration.ofSeconds(4)).until(() -> count(30) == 1);
    }

    @Test
    void oldTimeoutCannotRemoveNewMembershipOrPlayingMember() {
        waitingRoom(40);
        long id = db.queryForObject("SELECT id FROM room_members WHERE user_id=41", Long.class);
        rooms.leaveRoom(41, 40);
        db.update("INSERT INTO room_members(room_id,user_id,seat_no,is_host,is_ready) VALUES (40,41,2,false,false)");
        rooms.leaveIfDisconnected(41, 40, id);
        assertEquals(2, count(40));
        db.update("UPDATE rooms SET status='PLAYING' WHERE id=40");
        rooms.leaveIfDisconnected(41, 40, db.queryForObject("SELECT id FROM room_members WHERE user_id=41", Long.class));
        assertEquals(2, count(40));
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
