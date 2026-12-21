package com.ssafy.domain.room;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomQueryTest extends RoomApiTestSupport {
    @Test
    void readsActiveRoomsAndOrdersMembersBySeat() throws Exception {
        mvc.perform(get("/api/rooms")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].visibility").value("PRIVATE"))
                .andExpect(jsonPath("$[1].roomId").value(2))
                .andExpect(jsonPath("$[1].hostNickname").value("two"))
                .andExpect(jsonPath("$[1].memberCount").value(2))
                .andExpect(jsonPath("$[2].memberCount").value(1));
        mvc.perform(get("/api/rooms/2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(7))
                .andExpect(jsonPath("$.debateSeconds").value(180))
                .andExpect(jsonPath("$.members[0].ready").value(true))
                .andExpect(jsonPath("$.members[1].host").value(true))
                .andExpect(jsonPath("$.selectedTopicId").doesNotExist());
        for (int id : new int[]{3, 4, 99}) {
            mvc.perform(get("/api/rooms/{id}", id)).andExpect(status().isNotFound());
        }
        db.execute("DELETE FROM room_members");
        mvc.perform(get("/api/rooms")).andExpect(content().json("[]"));
    }
}
