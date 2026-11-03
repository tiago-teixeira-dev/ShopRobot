package com.example.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoTest {

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        TestDatabase.initializeUsers(TestDatabase.h2());
        userDao = new JdbcUserDao(TestDatabase.h2());
    }

    @Test
    void shouldSaveAndFindUser() {
        User user = new User(null, "Alice", "alice@example.com");

        User saved = userDao.save(user);
        Optional<User> found = userDao.findById(saved.id());

        assertNotNull(saved.id());
        assertTrue(found.isPresent());
        assertEquals("Alice", found.get().name());
        assertEquals("alice@example.com", found.get().email());
    }

    @Test
    void shouldUpdateAndDeleteUser() {
        User user = userDao.save(new User(null, "Bob", "bob@example.com"));
        userDao.update(new User(user.id(), "Robert", "robert@example.com"));

        Optional<User> updated = userDao.findById(user.id());
        assertTrue(updated.isPresent());
        assertEquals("Robert", updated.get().name());
        assertEquals("robert@example.com", updated.get().email());

        userDao.deleteById(user.id());
        assertTrue(userDao.findById(user.id()).isEmpty());
    }

    @Test
    void shouldReturnAllUsers() {
        userDao.save(new User(null, "Anna", "anna@example.com"));
        userDao.save(new User(null, "Bruno", "bruno@example.com"));

        List<User> users = userDao.findAll();

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> u.name().equals("Anna")));
        assertTrue(users.stream().anyMatch(u -> u.name().equals("Bruno")));
    }
}