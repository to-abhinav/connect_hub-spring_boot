package com.connect.hub.config;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.connect.hub.entities.Provider;
import com.connect.hub.entities.User;
import com.connect.hub.helpers.AppConstants;
import com.connect.hub.repositories.UserRepo;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    Logger logger = LoggerFactory.getLogger(OAuthAuthenticationSuccessHandler.class);

    @Autowired
    private UserRepo userRepo;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        logger.info("OAuthAuthenticationSuccessHandler");
        DefaultOAuth2User user = (DefaultOAuth2User) authentication.getPrincipal();

        logger.info(user.getName());
        user.getAttributes().forEach((key, value) -> {
            logger.info("{}=>{}", key, value);
        });

        logger.info(user.getAuthorities().toString());

        String email = user.getAttribute("email").toString();
        String name = user.getAttribute("name").toString();
        String picture = user.getAttribute("picture").toString();
        // create user and save in database

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setName(name);
        newUser.setProfilePic(picture);
        newUser.setPassword("Password");
        newUser.setUserId(UUID.randomUUID().toString());
        newUser.setProvider(Provider.GOOGLE);
        newUser.setEnabled(true);
        newUser.setEmailVerified(true);
        newUser.setProviderUserId(user.getName());
        newUser.setRoleList(List.of(AppConstants.USER_ROLE));
        newUser.setAbout("User created using google provider");

        User user2 =userRepo.findByEmail(email).orElse(null);
        if(user2==null){
            userRepo.save(newUser);
            logger.info("User saved: "+email);
        }

        new DefaultRedirectStrategy().sendRedirect(request, response, "/user/dashboard");
    }

}
