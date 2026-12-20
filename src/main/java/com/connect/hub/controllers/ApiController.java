package com.connect.hub.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connect.hub.entities.Contact;
import com.connect.hub.services.ContactService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api")
public class ApiController {
    // get contact of user


    private final ContactService contactService;

    ApiController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/contacts/{contactId}")
    public Contact geContact(@PathVariable String contactId) {
        return contactService.getContactById(contactId);
    }

}
