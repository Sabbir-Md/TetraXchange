package com.tetraxchange.user.dto.request;

import lombok.Data;

@Data
public class CreateUserRequest {

    private Integer identityId;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String bio;
}