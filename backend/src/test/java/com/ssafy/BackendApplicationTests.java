package com.ssafy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BackendApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoads() {
    }

    @Test
    void databaseConnectionTest() throws Exception {

        try (Connection connection = dataSource.getConnection()) {

            assertTrue(connection.isValid(3));

            System.out.println("MySQL 연결 성공!");
            System.out.println(connection.getMetaData().getURL());
        }
    }
}