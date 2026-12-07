package com.tetraxchange.identity.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IdentityResponse {

    private Integer id;
    private String username;
    private String email;
    private String role;

    // Authentication information
    private String accessToken;
    private String tokenType;
    private Long expiresIn;
}