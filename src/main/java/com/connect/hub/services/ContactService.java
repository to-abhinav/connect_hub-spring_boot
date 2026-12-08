package com.connect.hub.services;

import java.util.List;

import com.connect.hub.entities.Contact;

public interface ContactService {

    Contact save(Contact contact);

    Contact update(Contact contact);

    List<Contact> getAll();

    Contact getContactById(String id);

    void deleteContact(String id);

    List<Contact> search(String name, String email, String phoneNumber);

    List<Contact> getByUserId(String userId);
}
