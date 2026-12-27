package com.connect.hub.config;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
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

    private final UserRepo userRepo;

    OAuthAuthenticationSuccessHandler(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        // logger.info("OAuthAuthenticationSuccessHandler");

        var oAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;

        String clientId = oAuth2AuthenticationToken.getAuthorizedClientRegistrationId();

        // System.out.println("sout:" + clientId);
        // logger.info(clientId);

        var oauth2user = (DefaultOAuth2User) authentication.getPrincipal();
        // login with google
        if (clientId.equalsIgnoreCase("google")) {

            // logger.info(oauth2user.getName());
            // oauth2user.getAttributes().forEach((key, value) -> {
            //     logger.info("{}=>{}", key, value);
            // });

            // logger.info(oauth2user.getAuthorities().toString());

            String email = oauth2user.getAttribute("email").toString();
            String name = oauth2user.getAttribute("name").toString();
            String picture = oauth2user.getAttribute("picture").toString();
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
            newUser.setProviderUserId(oauth2user.getName());
            newUser.setRoleList(List.of(AppConstants.USER_ROLE));
            newUser.setAbout("User created using google provider");

            User user2 = userRepo.findByEmail(email).orElse(null);
            if (user2 == null) {
                userRepo.save(newUser);
                logger.info("User saved: " + email);
            }
        }
        // hadle with github
        else if (clientId.equalsIgnoreCase("github")) {
            oauth2user.getAttributes().forEach((key, value) -> {
                logger.info("{}->{}", key, value);
            });

            String email = oauth2user.getAttribute("email");
            if (email == null) {
                email = oauth2user.getAttribute("login") + "@github.com";
            }

            String name = oauth2user.getAttribute("name");
            if (name == null) {
                name = oauth2user.getAttribute("login");
            }

            String avatarUrl = oauth2user.getAttribute("avatar_url");

            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setProfilePic(avatarUrl);
            newUser.setPassword("Password");
            newUser.setProvider(Provider.GITHUB);
            newUser.setUserId(UUID.randomUUID().toString());
            newUser.setEnabled(true);
            newUser.setEmailVerified(true);
            newUser.setRoleList(List.of(AppConstants.USER_ROLE));
            newUser.setAbout("User created using githube provider");

            User user2 = userRepo.findByEmail(email).orElse(null);
            if (user2 == null) {
                userRepo.save(newUser);
                logger.info("User saved: " + email);
            }

        }

        new DefaultRedirectStrategy().sendRedirect(request, response, "/user/dashboard");
    }

}
