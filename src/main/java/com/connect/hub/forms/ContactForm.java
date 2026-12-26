package com.connect.hub.forms;

import org.springframework.web.multipart.MultipartFile;

import com.connect.hub.validator.ValidFile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
@ToString 
public class ContactForm {
    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "^(\\+91[- ]?)?[6-9]\\d{9}$", message = "Invalid mobile number")
    private String phoneNumber;

    private String address;
    private String description;
    private String websiteLink;
    private String linkedInLink;
    private boolean favorite;
    // create a custom annotation for validating the image file type, resolution and size 
    @ValidFile
    private MultipartFile contactImage; 
}
