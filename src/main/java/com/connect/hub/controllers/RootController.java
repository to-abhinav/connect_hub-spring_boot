package com.connect.hub.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.connect.hub.entities.User;
import com.connect.hub.helpers.GetEmailHelper;
import com.connect.hub.services.UserServices;

@ControllerAdvice
public class RootController {
    Logger logger = LoggerFactory.getLogger(RootController.class);

    private final UserServices userServices;

    RootController(UserServices userServices) {
        this.userServices = userServices;
    }

    @ModelAttribute
    public void addLoggedInUserToModel(Model model, Authentication authentication) {
        if (authentication == null) {
            return;
        }
        String userName = GetEmailHelper.getEmailOfLoggedInUser(authentication);
        logger.info("user logged in ->  {} ", userName);
        User user = userServices.getUserByEmail(userName);
        if (user == null) {
            return;
        }

        model.addAttribute("loggedInUser", user);
    }
}
