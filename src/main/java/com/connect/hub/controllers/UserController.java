package com.connect.hub.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.connect.hub.entities.User;
import com.connect.hub.helpers.GetEmailHelper;
import com.connect.hub.services.UserServices;

@Controller
@RequestMapping("/user")
public class UserController {

    Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserServices userServices;

    UserController(UserServices userServices) {
        this.userServices = userServices;
    }

    @ModelAttribute

    // for user dashboard
    @RequestMapping(value = "/dashboard", method = RequestMethod.GET)
    public String userDashboard() {
        return "user/dashboard";
    }

    // user profile
    @RequestMapping(value = "/profile", method = RequestMethod.GET)
    public String userProfile(Model model, Authentication authentication) {
        String userName = GetEmailHelper.getEmailOfLoggedInUser(authentication);
        logger.info("user logged in ->  {} ", userName);

        User user = userServices.getUserByEmail(userName);

        model.addAttribute("loggedInUser", user);
        System.out.println(user.getName());
        System.out.println(user.getEmail());
        return "user/profile";
    }

}
