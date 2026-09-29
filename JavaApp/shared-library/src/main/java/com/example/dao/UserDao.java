package com.example.dao;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    User save(User user);

    Optional<User> findById(Integer id);

    List<User> findAll();

    void update(User user);

    void deleteById(Integer id);
}