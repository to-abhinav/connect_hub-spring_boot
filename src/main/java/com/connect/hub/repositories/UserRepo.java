package com.connect.hub.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.connect.hub.entities.User;

@Repository
public interface UserRepo extends JpaRepository<User,String>{
    Optional<User> findByEmail(String email);
}
