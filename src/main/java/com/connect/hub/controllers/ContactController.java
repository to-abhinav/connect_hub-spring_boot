package com.connect.hub.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.connect.hub.entities.Contact;
import com.connect.hub.entities.User;
import com.connect.hub.forms.ContactForm;
import com.connect.hub.helpers.GetEmailHelper;
import com.connect.hub.helpers.Message;
import com.connect.hub.helpers.MessageEnum;
import com.connect.hub.services.ContactService;
import com.connect.hub.services.ImageService;
import com.connect.hub.services.UserServices;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/user/contacts")
public class ContactController {
    @Autowired
    private ContactService contactService;

    @Autowired
    private UserServices userServices;

    @Autowired
    private ImageService imageService;

    @RequestMapping("/add")
    public String addContactPage(Model model) {
        ContactForm contactForm = new ContactForm();
        model.addAttribute("contactForm", contactForm);

        return "user/addContact";
    }

    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public String saveContact(@Valid @ModelAttribute ContactForm contactForm, BindingResult result,
            Authentication authentication, HttpSession session) {
        // processing form data
        if (result.hasErrors()) {
            return "user/addContact";
        }

        String email = GetEmailHelper.getEmailOfLoggedInUser(authentication);
        User user = userServices.getUserByEmail(email);

        MultipartFile contactImage = contactForm.getContactImage();

        Contact contact = new Contact();
        if (contactImage != null && !contactImage.isEmpty()) {

            String fileName = UUID.randomUUID().toString();
            String imageUrl = imageService.uploadImage(contactForm.getContactImage(), fileName);
            contact.setPicture(imageUrl);
            contact.setCloudinaryImagePublicId(fileName);

        }
        contact.setName(contactForm.getName());
        contact.setEmail(contactForm.getEmail());
        contact.setPhoneNumber(contactForm.getPhoneNumber());
        contact.setFavorite(contactForm.isFavorite());
        contact.setAddress(contactForm.getAddress());
        contact.setDescription(contactForm.getDescription());
        contact.setLinkedInLink(contactForm.getLinkedInLink());
        contact.setWebsiteLink(contactForm.getWebsiteLink());
        contact.setUser(user);

        Contact savedContact = contactService.save(contact);
        System.out.println("Contact saved with ID: " + savedContact.getId());

        Message message = Message.builder().title("Contact Added").content("Contact added successfully!")
                .type(MessageEnum.green).build();
        session.setAttribute("message", message);

        System.out.println("this is the contact form data");
        System.out.println(contactForm);

        return "redirect:/user/contacts/add";
    }

    // view all contacts
    @RequestMapping
    public String viewContacts(@RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction,
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model,
            Authentication authentication) {
        String email = GetEmailHelper.getEmailOfLoggedInUser(authentication);
        User user = userServices.getUserByEmail(email);
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        String trimmedKeyword = keyword == null ? "" : keyword.trim();

        Page<Contact> contacts = fetchContactsPage(user, trimmedKeyword, safePage, safeSize, sortBy, direction);
        if (contacts == null) {
            contacts = Page.empty();
        }
        if (contacts.getTotalPages() > 0 && safePage >= contacts.getTotalPages()) {
            safePage = contacts.getTotalPages() - 1;
            contacts = fetchContactsPage(user, trimmedKeyword, safePage, safeSize, sortBy, direction);
        }

        model.addAttribute("contacts", contacts);
        model.addAttribute("pageNumbers", buildPageNumbers(contacts.getNumber(), contacts.getTotalPages()));
        model.addAttribute("pageSize", safeSize);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("keyword", trimmedKeyword);
        return "user/contacts";
    }

    private Page<Contact> fetchContactsPage(User user, String keyword, int page, int size, String sortBy,
            String direction) {
        if (keyword.isEmpty()) {
            return contactService.getByUser(user, page, size, sortBy, direction);
        }
        return contactService.searchByUser(user, keyword, page, size, sortBy, direction);
    }

  
    
    static List<Integer> buildPageNumbers(int currentPage, int totalPages) {
        List<Integer> pages = new ArrayList<>();
        if (totalPages <= 0) {
            return pages;
        }
        if (totalPages <= 7) {
            for (int i = 0; i < totalPages; i++) {
                pages.add(i);
            }
            return pages;
        }

        pages.add(0);

        int windowStart = Math.max(1, currentPage - 1);
        int windowEnd = Math.min(totalPages - 2, currentPage + 1);

        if (windowStart > 2) {
            pages.add(null);
        } else {
            windowStart = 1;
        }

        if (windowEnd < totalPages - 3) {
            for (int i = windowStart; i <= windowEnd; i++) {
                pages.add(i);
            }
            pages.add(null);
        } else {
            for (int i = windowStart; i <= totalPages - 2; i++) {
                pages.add(i);
            }
        }

        pages.add(totalPages - 1);
        return pages;
    }

    //serach handler
    
}
