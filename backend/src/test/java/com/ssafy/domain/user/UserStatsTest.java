package com.ssafy.domain.user;

import com.ssafy.domain.user.dto.UserStatsResponse;
import com.ssafy.domain.user.mapper.UserMapper;
import org.apache.ibatis.session.Configuration;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserStatsTest {

    @Test
    void 판정이_끝난_경기만_내_진영_점수로_계산한다() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:stats;MODE=MySQL;DB_CLOSE_DELAY=-1");
        new JdbcTemplate(source).execute("""
                CREATE TABLE game_players(game_id BIGINT, user_id BIGINT, side CHAR(1));
                CREATE TABLE judgments(game_id BIGINT, status VARCHAR(20), winner_user_id BIGINT, score_a INT, score_b INT);
                INSERT INTO game_players VALUES (1,1,'A'),(1,2,'B'),(2,1,'B'),(2,2,'A'),(3,1,'A'),(3,2,'B'),(4,1,'A');
                INSERT INTO judgments VALUES (1,'COMPLETED',1,90,70),(2,'COMPLETED',2,80,75),(3,'FAILED',NULL,NULL,NULL);
                """);
        var config = new Configuration();
        config.setMapUnderscoreToCamelCase(true);
        var factory = new SqlSessionFactoryBean();
        factory.setConfiguration(config);
        factory.setDataSource(source);
        factory.setMapperLocations(new ClassPathResource("mappers/user/UserMapper.xml"));
        var users = new SqlSessionTemplate(factory.getObject()).getMapper(UserMapper.class);

        assertEquals(new UserStatsResponse(2, 1, 82.5), users.getUserStats(1));
        assertEquals(new UserStatsResponse(0, 0, null), users.getUserStats(9));
    }
}
