package com.connect.hub.helpers;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class GetEmailHelper {
    public static String getEmailOfLoggedInUser(Authentication authentication) {

        // Principal principal = (Principal) authentication.getPrincipal();

        if (authentication instanceof OAuth2AuthenticationToken oAuth2AuthenticationToken) {
            // to user kisi provider se login kiya hai
            String clientId = oAuth2AuthenticationToken.getAuthorizedClientRegistrationId();
            System.out.println("*********" + clientId);
            // singed with google
            if (clientId.equalsIgnoreCase("google")) {
                var oauth2user = (OAuth2User) authentication.getPrincipal();
                oauth2user.getAttributes().forEach((key, val) -> {
                    System.out.println("* " + key + " -> " + val);
                });
                return oauth2user.getAttribute("email");
            }
            // if github
            else if (clientId.equalsIgnoreCase("github")) {
                var oauth2user = (OAuth2User) authentication.getPrincipal();
                oauth2user.getAttributes().forEach((key, val) -> {
                    System.out.println("* " + key + " -> " + val);
                });
                System.out.println("user******" + oauth2user);
                System.out.println("getting email from github client-->" + clientId);
                String email = oauth2user.getAttribute("email");
                return email != null ? email : oauth2user.getAttribute("login") + "@github.com";
            }

        } else {
            // logged in with email ad password
            // if signed in wiht email password

            return authentication.getName();
        }

        return "It returned something";
    }
}
