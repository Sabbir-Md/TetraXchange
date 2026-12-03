// dto/response/IdentityResponse.java
package com.tetraxchange.identity.dto.response;
import lombok.Data;

@Data
public class IdentityResponse {
    private Integer id;
    private String username;
    private String email;
    private String role;
}