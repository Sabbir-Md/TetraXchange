
package com.tetraxchange.identity.dto.response;

import java.time.LocalDateTime;

public record AdminAccountResponse(

        Integer id,

        String username,

        String email,

        String role,

        Boolean isActive,

        LocalDateTime createdAt

) {}
