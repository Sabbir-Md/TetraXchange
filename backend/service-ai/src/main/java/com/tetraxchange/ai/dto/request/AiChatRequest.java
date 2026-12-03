
package com.tetraxchange.ai.dto.request;

import lombok.Data;

@Data
public class AiChatRequest {

    private Long userId;

    private String conversationId;

    private String message;

    private String context;
}
