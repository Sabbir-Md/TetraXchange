package com.tetraxchange.user.dto.response;

import lombok.Data;

@Data
public class PublicUserResponse {

    private Integer id;
    private String firstName;
    private String lastName;
    private String username;
    private String bio;
    private String avatarUrl;
}