package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.entity.User;

import java.util.List;

public interface UserService {

    List<User> getAllUsers();

    User findUserById(int id);

    boolean saveUser(User user);

    void updateUser(User user);

    boolean deleteUser(int userId);

}