package com.connect.hub.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.connect.hub.entities.User;

@Service
public interface UserServices {
    User saveUser(User user);

    Optional<User> getUserById(String id);

    Optional<User> updateUser(User user);

    void deleteUser(String id);

    boolean isUserExist(String userId);

    boolean isUserExistByEmail(String email);

    List<User> getAllUsers();
}
