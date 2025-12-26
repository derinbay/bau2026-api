package com.trendyol.member.typlus.util;

import com.trendyol.member.typlus.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserTestDataBuilder {

    public static User createDefaultUser() {
        return new User(
                1L,
                "testuser" + UUID.randomUUID().toString().substring(0, 8),
                "Test",
                "User",
                "testuser@example.com",
                "password123",
                "1234567890",
                1
        );
    }

    public static User createUserWithCustomUsername(String username) {
        User user = createDefaultUser();
        user.setUsername(username);
        return user;
    }

    public static User createUserWithCustomEmail(String email) {
        User user = createDefaultUser();
        user.setEmail(email);
        return user;
    }

    public static List<User> createUserList(int count) {
        List<User> users = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            User user = createDefaultUser();
            user.setId((long) (i + 1));
            users.add(user);
        }
        return users;
    }

    public static User[] createUserArray(int count) {
        return createUserList(count).toArray(new User[0]);
    }
}


