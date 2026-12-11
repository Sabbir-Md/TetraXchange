// dto/request/RegisterRequest.java
package com.tetraxchange.identity.dto.request;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String role; // Optional: defaults to BUYER if null
}