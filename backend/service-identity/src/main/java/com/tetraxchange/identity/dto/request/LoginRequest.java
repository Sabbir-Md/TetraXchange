// dto/request/LoginRequest.java
package com.tetraxchange.identity.dto.request;
import lombok.Data;

@Data
public class LoginRequest {
    private String usernameOrEmail;
    private String password;
}