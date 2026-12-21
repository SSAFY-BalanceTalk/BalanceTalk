package com.ssafy.domain.room;

import com.ssafy.domain.room.controller.RoomController;
import com.ssafy.domain.room.mapper.RoomMapper;
import com.ssafy.domain.room.mapper.RoomMemberMapper;
import com.ssafy.domain.room.service.RoomServiceImpl;
import org.apache.ibatis.session.Configuration;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomQueryTest {
    @Test
    void readsOnlyActivePublicRoomsAndOrdersMembersBySeat() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:rooms;MODE=MySQL;DB_CLOSE_DELAY=-1");
        var db = new JdbcTemplate(source);
        db.execute("CREATE TABLE users(id BIGINT, nickname VARCHAR(12))");
        db.execute("""
                CREATE TABLE rooms(id BIGINT, category_id BIGINT, title VARCHAR(30), status VARCHAR(20),
                    visibility VARCHAR(10), opening_seconds INT DEFAULT 60, debate_seconds INT DEFAULT 180,
                    closing_seconds INT DEFAULT 60, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, closed_at TIMESTAMP)
                """);
        db.execute("CREATE TABLE room_members(room_id BIGINT, user_id BIGINT, seat_no INT, is_host BOOLEAN, is_ready BOOLEAN)");
        db.execute("INSERT INTO users VALUES (1,'one'),(2,'two'),(3,'three'),(4,'four'),(5,'five')");
        db.execute("""
                INSERT INTO rooms(id,category_id,title,status,visibility) VALUES
                (1,7,'first','WAITING','PUBLIC'),(2,7,'second','PLAYING','PUBLIC'),
                (3,7,'secret','WAITING','PRIVATE'),(4,7,'closed','CLOSED','PUBLIC')
                """);
        db.execute("""
                INSERT INTO room_members VALUES (1,1,1,true,false),(2,2,2,true,false),
                (2,3,1,false,true),(3,4,1,true,false),(4,5,1,true,false)
                """);

        var factory = new SqlSessionFactoryBean();
        var config = new Configuration();
        config.setMapUnderscoreToCamelCase(true);
        factory.setConfiguration(config);
        factory.setDataSource(source);
        factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath:/mappers/room/*.xml"));
        var session = new SqlSessionTemplate(factory.getObject());
        var service = new RoomServiceImpl(session.getMapper(RoomMapper.class), session.getMapper(RoomMemberMapper.class));
        var mvc = MockMvcBuilders.standaloneSetup(new RoomController(service)).build();

        mvc.perform(get("/api/rooms")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].roomId").value(2))
                .andExpect(jsonPath("$[0].hostNickname").value("two"))
                .andExpect(jsonPath("$[0].memberCount").value(2))
                .andExpect(jsonPath("$[1].memberCount").value(1));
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
