package com.ssafy.domain.room;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomReadyTest extends RoomApiTestSupport {
    private MockHttpServletRequestBuilder ready(long roomId, String body) {
        return put("/api/rooms/{id}/members/me/ready", roomId).contentType("application/json").content(body);
    }

    @Test
    void eitherMemberCanSetAndCancelOnlyTheirOwnReadiness() throws Exception {
        db.execute("UPDATE rooms SET status = 'WAITING' WHERE id = 2");
        for (int i = 0; i < 2; i++) {
            mvc.perform(ready(2, "{\"ready\":true}").with(asUser(2))).andExpect(status().isNoContent());
        }
        mvc.perform(ready(2, "{\"ready\":false}").with(asUser(3))).andExpect(status().isNoContent());
        mvc.perform(get("/api/rooms/2"))
                .andExpect(jsonPath("$.members[0].ready").value(false))
                .andExpect(jsonPath("$.members[1].ready").value(true))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        String body = "{\"ready\":true}";
        mvc.perform(ready(1, body)).andExpect(status().isUnauthorized());
        mvc.perform(ready(1, body).with(asUser(2))).andExpect(status().isNotFound());
        mvc.perform(ready(4, body).with(asUser(5))).andExpect(status().isNotFound());
        mvc.perform(ready(2, body).with(asUser(2))).andExpect(status().isConflict());
        mvc.perform(ready(1, "{}").with(asUser(1))).andExpect(status().isBadRequest());
        mvc.perform(ready(1, "{\"ready\":null}").with(asUser(1))).andExpect(status().isBadRequest());
    }
}
