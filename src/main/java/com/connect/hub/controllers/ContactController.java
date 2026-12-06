package com.connect.hub.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.connect.hub.forms.ContactForm;

@Controller
@RequestMapping("/user/contacts")
public class ContactController {
    @RequestMapping("/add")
    public String addContactPage(Model model) {
        ContactForm contactForm = new ContactForm();
        model.addAttribute("contactForm",contactForm);
        
        return "user/addContact";
    }
    @RequestMapping(value="/add",method = RequestMethod.POST)
    public String saveContact(@ModelAttribute ContactForm contactForm){
        //processing form data
        
        System.out.println("sout this is the map");
        System.out.println(contactForm);
        
        return "redirect:/user/contacts/add";
    }
}
