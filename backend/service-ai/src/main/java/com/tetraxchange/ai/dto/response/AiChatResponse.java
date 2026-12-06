
package com.tetraxchange.ai.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiChatResponse {

    private Long id;

    private String conversationId;

    private String message;

    private String reply;

    private String modelName;

    private String status;

    private LocalDateTime createdAt;
}
