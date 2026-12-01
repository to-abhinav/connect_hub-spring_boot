package com.connect.hub.forms;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterForm {

    @NotBlank(message = "Please enter your full name")
    @Size(min = 3, message = "Name must be at least 3 characters long")
    private String name;

    @NotBlank(message = "Please enter your email address")
    @Email(message = "Please enter a valid email (e.g. you@example.com)")
    private String email;
    @NotBlank(message = "Password is Required")
    @Size(min = 7, message = "minimum 7 characters are required")
    private String password;

    @NotBlank(message = "Please re-enter your password to confirm")
    private String confirmPassword;
    @NotBlank(message = "Phone Number is Required")
    @Size(min = 9, max = 12, message = "Enter valid phone number")
    private String phone;

    @NotBlank(message = "Tell us a little about yourself")
    private String about;
}
