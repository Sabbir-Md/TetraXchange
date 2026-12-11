package com.tetraxchange.user.dto.response;

import lombok.Data;

@Data
public class UserResponse {

    private Integer id;
    private Integer identityId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String bio;
    private String avatarUrl;
    private String username;
}