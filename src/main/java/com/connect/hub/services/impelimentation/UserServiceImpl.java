package com.connect.hub.services.impelimentation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.connect.hub.entities.User;
import com.connect.hub.helpers.AppConstants;
import com.connect.hub.helpers.ResourceNotFoundException;
import com.connect.hub.repositories.UserRepo;
import com.connect.hub.services.UserServices;

@Service
public class UserServiceImpl implements UserServices {

    private final PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepo userRepo;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    UserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User saveUser(User user) {
        String userId = UUID.randomUUID().toString();
        user.setUserId(userId);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        logger.info(user.getProvider().toString());
        //setting the user role

        user.setRoleList(List.of(AppConstants.USER_ROLE));
        return userRepo.save(user);
    }

    @Override
    public Optional<User> getUserById(String id) {
        return userRepo.findById(id);
    }

    @Override
    public Optional<User> updateUser(User user) {
        User prevUser = userRepo.findById(user.getUserId()).orElseThrow(() -> new ResourceNotFoundException());

        prevUser.setName(user.getName());
        prevUser.setEmail(user.getEmail());
        prevUser.setAbout(user.getAbout());
        prevUser.setPassword(user.getPassword());
        prevUser.setPhone(user.getPhone());
        prevUser.setProfilePic(user.getProfilePic());
        prevUser.setEnabled(user.isEnabled());
        prevUser.setEmailVerified(user.isEmailVerified());
        prevUser.setPhoneVerified(user.isPhoneVerified());
        prevUser.setProvider(user.getProvider());
        prevUser.setProviderUserId(user.getProviderUserId());

        User savedUser = userRepo.save(prevUser);
        return Optional.ofNullable(savedUser);

    }

    @Override
    public void deleteUser(String id) {
        User prevUser = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException());
        userRepo.delete(prevUser);

    }

    @Override
    public boolean isUserExist(String userId) {
        User user = userRepo.findById(userId).orElse(null);
        return (user != null) ? true : false;
    }

    @Override
    public boolean isUserExistByEmail(String email) {
        User user = userRepo.findByEmail(email).orElse(null);
        return (user != null) ? true : false;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

}
