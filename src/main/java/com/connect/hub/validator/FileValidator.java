package com.connect.hub.validator;

import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FileValidator implements ConstraintValidator<ValidFile,MultipartFile> {

    private static final long MAX_FILE_SIZE= 1024*1024*2;
    private static final Set<String> ALLOWED_CONTENT_TYPE= Set.of("image/png", "image/jpeg");
    @Override
    public boolean isValid(MultipartFile value, ConstraintValidatorContext context) {
        if(value == null || value.isEmpty()) return true;

        if(value.getSize() >MAX_FILE_SIZE) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("File size should be less than 2MB ").addConstraintViolation();
            return false;

        }
        System.out.println("..................................%%%%%%");
        System.out.println(value.getContentType());
        //check the file type
        String contentType = value.getContentType();
        if(contentType == null || !ALLOWED_CONTENT_TYPE.contains(contentType.toLowerCase())){
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Only PNG and JPEG files are allowed").addConstraintViolation();
            return false;
        }

        return true;
    }



}
