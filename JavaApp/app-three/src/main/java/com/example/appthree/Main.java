package com.example.appthree;

import com.example.dao.User;

public class Main {
    public static void main(String[] args) {
        // No database here: the Oracle schema (NFR06) has no users table.
        User user = new User(null, "Third App", "third-app@example.com");

        System.out.println("Third application user: " + UserLabel.format(user));
    }
}
