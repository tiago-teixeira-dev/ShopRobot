package com.example.dao;

import com.example.domain.Level;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JdbcLevelDaoTest {

    private JdbcLevelDao dao;

    @BeforeEach
    void setUp() throws Exception {
        DataSource dataSource = DatabaseConfig.getDataSource();
        try (Connection connection = dataSource.getConnection();
             InputStreamReader reader = new InputStreamReader(
                     getClass().getResourceAsStream("/uslp04-sample-data.sql"))) {
            RunScript.execute(connection, reader);
        }
        dao = new JdbcLevelDao(dataSource);
    }

    @Test
    void findAllReturnsLevelsOrderedByNumber() {
        List<Level> levels = dao.findAll();

        assertEquals(3, levels.size());
        assertEquals(0, levels.get(0).getNumber());
        assertEquals("Food court", levels.get(0).getName());
        assertNull(levels.get(1).getName());
    }
}