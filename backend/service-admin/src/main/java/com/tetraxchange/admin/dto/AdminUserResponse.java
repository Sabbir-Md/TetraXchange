
package com.tetraxchange.admin.dto;

import java.time.LocalDateTime;

public record AdminUserResponse(

        Integer id,

        String username,

        String email,

        String role,

        Boolean isActive,

        LocalDateTime createdAt

) {}
