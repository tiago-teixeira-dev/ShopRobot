package com.example.appthree;

import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcUserDao;
import com.example.dao.User;
import com.example.dao.UserDao;

public class Main {
    public static void main(String[] args) {
        DatabaseConfig.initialize();

        UserDao userDao = new JdbcUserDao(DatabaseConfig.getDataSource());
        User user = userDao.save(new User(null, "Third App", "third-app@example.com"));

        System.out.println("Third application saved: " + UserLabel.format(user));
    }
}