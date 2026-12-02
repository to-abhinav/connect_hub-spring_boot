package com.connect.hub.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.connect.hub.entities.User;
import com.connect.hub.forms.RegisterForm;
import com.connect.hub.helpers.Message;
import com.connect.hub.helpers.MessageEnum;
import com.connect.hub.services.UserServices;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private final UserServices userServices;

    PageController(UserServices userServices) {
        this.userServices = userServices;
    }

    @GetMapping("/")
    public String homeRequest(@RequestParam String param) {
        return "redirect:/home";
    }

    @RequestMapping("/home")
    public String homePage(Model model) {
        System.out.println("Request received for home page");
        model.addAttribute("name", "Hello This is Harry here");
        model.addAttribute("unnacessery", "This is unnacessery part");
        return "Home";
    }

    @RequestMapping("/about")
    public String aboutUs() {
        System.out.println("About us page loding");
        return "About";
    }

    @RequestMapping("/services")
    public String servicesPage() {
        System.out.println("services Page");
        return "Services";
    }

    @RequestMapping("/contact")
    public String contactPage() {
        System.out.println("contact Page");
        return "contact";
    }

    @RequestMapping("/login")
    public String loginPage() {
        System.out.println("login Page");
        return "login";
    }

    @RequestMapping("/register")
    public String registerPage(Model model) {
        System.out.println("Sign-Up Page");
        RegisterForm registerForm = new RegisterForm();
        model.addAttribute("registerForm", registerForm);
        return "register";
    }

    @RequestMapping(value = "/register-user", method = RequestMethod.POST)
    public String handleRegisterPost(@Valid @ModelAttribute RegisterForm registerForm, BindingResult bindingResult,
            HttpSession session) {
        System.out.println("Processing registration");

        // If validation errors exist, return to the form (field errors will display)
        if (bindingResult.hasErrors()) {
            return "register";
        }

        User user = new User();
        user.setName(registerForm.getName());
        user.setEmail(registerForm.getEmail());
        user.setPassword(registerForm.getPassword());
        user.setPhone(registerForm.getPhone());
        user.setAbout(registerForm.getAbout());
        user.setProfilePic("/images/defaultProfileImage.webp");

        User savedUser = userServices.saveUser(user);
        System.out.println("User Saved: " + savedUser);
        Message message = Message.builder().title("Success!").content("User Registered Successfully")
                .type(MessageEnum.green).build();
        session.setAttribute("message", message);
        return "redirect:/register";
    }

}
