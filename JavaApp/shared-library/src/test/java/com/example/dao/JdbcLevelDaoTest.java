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

/**
 * Tests {@link JdbcLevelDao} against the H2 sample data.
 */
class JdbcLevelDaoTest {

    private JdbcLevelDao dao;

    /**
     * Recreates the tables and sample data from {@code uslp04-sample-data.sql}
     * before each test, so every test starts from the same state.
     *
     * @throws Exception if the script cannot be read or executed
     */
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

    /**
     * Tests that all levels are returned ordered by level number, and that a
     * level without a name keeps a null name.
     */
    @Test
    void findAllReturnsLevelsOrderedByNumber() {
        List<Level> levels = dao.findAll();

        assertEquals(3, levels.size());
        assertEquals(0, levels.get(0).getNumber());
        assertEquals("Food court", levels.get(0).getName());
        assertNull(levels.get(1).getName());
    }
}