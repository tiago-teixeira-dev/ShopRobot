package com.example.appthree;

import com.example.dao.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserLabelTest {
    @Test
    void formatsUserNameAndEmail() {
        User user = new User(1, "Alice", "alice@example.com");

        assertEquals("Alice <alice@example.com>", UserLabel.format(user));
    }
}