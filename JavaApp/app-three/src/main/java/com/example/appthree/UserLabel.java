package com.example.appthree;

import com.example.dao.User;

public final class UserLabel {
    private UserLabel() {
    }

    public static String format(User user) {
        return "%s <%s>".formatted(user.name(), user.email());
    }
}