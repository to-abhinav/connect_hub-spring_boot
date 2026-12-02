package com.connect.hub.services.impelimentation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.connect.hub.repositories.UserRepo;

@Service
public class SecurityCustomUserDetailService implements UserDetailsService {

    private final UserRepo UserRepo;

    SecurityCustomUserDetailService(UserRepo UserRepo) {
        this.UserRepo = UserRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return UserRepo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
    }
}
