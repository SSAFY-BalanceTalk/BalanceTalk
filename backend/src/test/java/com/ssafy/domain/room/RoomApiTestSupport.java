package com.ssafy.domain.room;

import com.ssafy.domain.argument.controller.ArgumentController;
import com.ssafy.domain.argument.mapper.ArgumentMapper;
import com.ssafy.domain.argument.service.ArgumentService;
import com.ssafy.domain.argument.service.ArgumentServiceImpl;
import com.ssafy.domain.game.controller.GameController;
import com.ssafy.domain.game.mapper.GameMapper;
import com.ssafy.domain.game.service.GameServiceImpl;
import com.ssafy.domain.game.service.GameService;
import com.ssafy.domain.game.service.GameStageScheduler;
import com.ssafy.domain.room.controller.RoomController;
import com.ssafy.domain.room.mapper.RoomMapper;
import com.ssafy.domain.room.mapper.RoomMemberMapper;
import com.ssafy.domain.room.service.RoomService;
import com.ssafy.domain.room.service.RoomServiceImpl;

import java.util.List;
import java.util.UUID;
import org.apache.ibatis.session.Configuration;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

abstract class RoomApiTestSupport {
    private final RequestAttributeSecurityContextRepository contexts = new RequestAttributeSecurityContextRepository();

    protected RequestPostProcessor asUser(long id) {
        return request -> {
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(id, null, List.of()));
            contexts.saveContext(context, request, null);
            return request;
        };
    }

    protected JdbcTemplate db;
    protected MockMvc mvc;
    protected GameStageScheduler scheduler;
    protected GameService gameService;

    @BeforeEach
    void setup() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        db = new JdbcTemplate(source);
        db.execute("CREATE TABLE users(id BIGINT NOT NULL, nickname VARCHAR(12))");
        db.execute("""
                CREATE TABLE rooms(id BIGINT NOT NULL, category_id BIGINT, title VARCHAR(30), status VARCHAR(20),
                    visibility VARCHAR(10), password_hash VARCHAR(100), invite_code VARCHAR(20) UNIQUE, opening_seconds INT DEFAULT 60, debate_seconds INT DEFAULT 180,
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
        factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath:/mappers/**/*.xml"));
        var session = new SqlSessionTemplate(factory.getObject());
        var service = new RoomServiceImpl(session.getMapper(RoomMapper.class), session.getMapper(RoomMemberMapper.class),
                session.getMapper(GameMapper.class), event -> {});
        var transaction = new TransactionInterceptor();
        transaction.setTransactionManager(new DataSourceTransactionManager(source));
        transaction.setTransactionAttributeSource(new AnnotationTransactionAttributeSource());
        var proxy = new ProxyFactory(service);
        proxy.addAdvice(transaction);
        var roomService = (RoomService) proxy.getProxy();
        var game = new ProxyFactory(new GameServiceImpl(session.getMapper(GameMapper.class),
                session.getMapper(RoomMapper.class), session.getMapper(RoomMemberMapper.class), roomService, event -> {}));
        game.addAdvice(transaction);
        gameService = (GameService) game.getProxy();
        scheduler = new GameStageScheduler(session.getMapper(GameMapper.class), gameService);
        var arguments = new ProxyFactory(new ArgumentServiceImpl(session.getMapper(ArgumentMapper.class),
                session.getMapper(RoomMapper.class), gameService, event -> {}));
        arguments.addAdvice(transaction);
        mvc = MockMvcBuilders.standaloneSetup(new RoomController(roomService), new GameController(gameService),
                        new ArgumentController((ArgumentService) arguments.getProxy()))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .addFilters(new SecurityContextHolderFilter(contexts))
                .build();
    }
}
