package com.tetraxchange.user.dto.request;

import lombok.Data;

@Data
public class CreateUserRequest {

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String bio;
}