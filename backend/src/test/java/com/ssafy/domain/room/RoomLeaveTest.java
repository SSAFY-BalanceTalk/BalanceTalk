package com.ssafy.domain.room;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomLeaveTest extends RoomApiTestSupport {
    private static final String LEAVE = "/api/rooms/{id}/members/me";

    private void preparePair() {
        db.execute("UPDATE rooms SET status = 'WAITING' WHERE id = 2");
        db.execute("UPDATE room_members SET is_ready = TRUE WHERE room_id = 2");
    }

    @ParameterizedTest
    @CsvSource({"2,3", "3,2"})
    void remainingPlayerIsUnreadyHost(long leaving, long remaining) throws Exception {
        preparePair();
        mvc.perform(delete(LEAVE, 2).with(asUser(leaving))).andExpect(status().isNoContent());
        mvc.perform(get("/api/rooms/2"))
                .andExpect(jsonPath("$.members.length()").value(1))
                .andExpect(jsonPath("$.members[0].userId").value(remaining))
                .andExpect(jsonPath("$.members[0].host").value(true))
                .andExpect(jsonPath("$.members[0].ready").value(false));
        mvc.perform(post("/api/rooms/2/join").with(asUser(leaving))).andExpect(status().isOk());
    }

    @Test
    void lastPlayerClosesRoomWithoutDeletingIt() throws Exception {
        mvc.perform(delete(LEAVE, 1).with(asUser(1))).andExpect(status().isNoContent());
        assertClosed(1);
        mvc.perform(get("/api/rooms/1")).andExpect(status().isNotFound());
        mvc.perform(delete(LEAVE, 1).with(asUser(1))).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRequestsWithoutRemovingPlayers() throws Exception {
        mvc.perform(delete(LEAVE, 1)).andExpect(status().isUnauthorized());
        mvc.perform(delete(LEAVE, 1).with(asUser(2))).andExpect(status().isNotFound());
        mvc.perform(delete(LEAVE, 99).with(asUser(1))).andExpect(status().isNotFound());
        mvc.perform(delete(LEAVE, 2).with(asUser(2))).andExpect(status().isConflict());
        assertEquals(5, db.queryForObject("SELECT COUNT(*) FROM room_members", Integer.class));
    }

    @Test
    void simultaneousDeparturesCloseRoom() throws Exception {
        preparePair();
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var host = pool.submit(() -> leave(start, 2));
            var guest = pool.submit(() -> leave(start, 3));
            assertEquals(204, host.get());
            assertEquals(204, guest.get());
        }
        assertClosed(2);
    }

    private int leave(CyclicBarrier start, long userId) throws Exception {
        start.await(5, TimeUnit.SECONDS);
        return mvc.perform(delete(LEAVE, 2).with(asUser(userId))).andReturn().getResponse().getStatus();
    }

    private void assertClosed(long id) {
        assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM room_members WHERE room_id = ?", Integer.class, id));
        assertEquals(1, db.queryForObject(
                "SELECT COUNT(*) FROM rooms WHERE id = ? AND status = 'CLOSED' AND closed_at IS NOT NULL",
                Integer.class, id));
    }
}
