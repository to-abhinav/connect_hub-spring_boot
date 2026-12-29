package com.connect.hub.services;

import java.util.List;

import org.springframework.data.domain.Page;

import com.connect.hub.entities.Contact;
import com.connect.hub.entities.User;

public interface ContactService {

    Contact save(Contact contact);

    Contact update(Contact contact);

    List<Contact> getAll();

    Contact getContactById(String id);

    void deleteContact(String id);

    List<Contact> search(String name, String email, String phoneNumber);

    List<Contact> getByUserId(String userId);

    Page<Contact> getByUser(User user, int page, int size, String sortBy, String direction);

    Page<Contact> searchByUser(User user, String keyword, int page, int size, String sortBy, String direction);
}
