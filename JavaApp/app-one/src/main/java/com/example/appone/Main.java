package com.example.appone;

import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcUserDao;
import com.example.dao.User;
import com.example.dao.UserDao;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        DatabaseConfig.initialize();

        UserDao userDao = new JdbcUserDao(DatabaseConfig.getDataSource());

        User user1 = userDao.save(new User(null, "Alice", "alice@example.com"));
        User user2 = userDao.save(new User(null, "Bob", "bob@example.com"));

        System.out.println("Saved users: " + user1 + ", " + user2);
        System.out.println("All users: " + userDao.findAll());

        userDao.update(new User(user1.id(), "Alice Updated", "alice.updated@example.com"));
        System.out.println("Updated user: " + userDao.findById(user1.id()).orElseThrow());

        userDao.deleteById(user2.id());
        List<User> remaining = userDao.findAll();
        System.out.println("Remaining users: " + remaining);
    }
}