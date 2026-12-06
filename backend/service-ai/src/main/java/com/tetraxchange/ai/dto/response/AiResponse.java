
package com.tetraxchange.ai.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiResponse {

    private Long id;

    private String requestType;

    private String output;

    private String modelName;

    private String status;

    private LocalDateTime createdAt;
}
