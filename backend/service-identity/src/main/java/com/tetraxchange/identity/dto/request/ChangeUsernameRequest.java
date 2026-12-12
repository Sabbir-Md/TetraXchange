package com.tetraxchange.identity.dto.request;

import lombok.Data;

@Data
public class ChangeUsernameRequest {

    private String currentPassword;

    private String newUsername;
}
