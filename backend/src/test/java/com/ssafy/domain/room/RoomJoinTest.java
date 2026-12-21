package com.ssafy.domain.room;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomJoinTest extends RoomApiTestSupport {
    private static final String JOIN = "/api/rooms/{id}/join";

    @BeforeEach
    void preparePlayers() {
        db.execute("INSERT INTO users VALUES (6,'six'),(7,'seven')");
        db.execute("UPDATE room_members SET is_ready = TRUE WHERE room_id = 1");
    }

    @Test
    void fillsVacantSeatAndResetsReadiness() throws Exception {
        db.execute("UPDATE room_members SET seat_no = 2 WHERE room_id = 1");
        mvc.perform(post(JOIN, 1).with(asUser(6)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members.length()").value(2))
                .andExpect(jsonPath("$.members[0].userId").value(6))
                .andExpect(jsonPath("$.members[0].seatNo").value(1))
                .andExpect(jsonPath("$.members[0].host").value(false))
                .andExpect(jsonPath("$.members[0].ready").value(false))
                .andExpect(jsonPath("$.members[1].host").value(true))
                .andExpect(jsonPath("$.members[1].ready").value(false));
        mvc.perform(post(JOIN, 1).with(asUser(7))).andExpect(status().isConflict());
    }

    @Test
    void rejectsUnavailableUsersAndRooms() throws Exception {
        mvc.perform(post(JOIN, 1)).andExpect(status().isUnauthorized());
        mvc.perform(post(JOIN, 1).with(asUser(99))).andExpect(status().isUnauthorized());
        mvc.perform(post(JOIN, 1).with(asUser(1))).andExpect(status().isConflict());
        mvc.perform(post(JOIN, 1).with(asUser(2))).andExpect(status().isConflict());
        mvc.perform(post(JOIN, 2).with(asUser(6))).andExpect(status().isConflict());
        for (int id : new int[]{3, 4, 99}) {
            mvc.perform(post(JOIN, id).with(asUser(6))).andExpect(status().isNotFound());
        }
    }

    @Test
    void onlyOnePlayerGetsLastSeat() throws Exception {
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> join(start, 6));
            var second = pool.submit(() -> join(start, 7));
            assertEquals(Set.of(200, 409), Set.of(first.get(), second.get()));
        }
        assertEquals(2, db.queryForObject("SELECT COUNT(*) FROM room_members WHERE room_id = 1", Integer.class));
    }

    private int join(CyclicBarrier start, long user) throws Exception {
        start.await(5, TimeUnit.SECONDS);
        return mvc.perform(post(JOIN, 1).with(asUser(user))).andReturn().getResponse().getStatus();
    }
}
