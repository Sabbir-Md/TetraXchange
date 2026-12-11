package com.tetraxchange.chat.dto.response;
import lombok.Data;
import java.time.LocalDateTime;
@Data public class MessageResponse {
 private Long id,conversationId,senderId;
 private String requestId,content;
 private Boolean isRead;
 private LocalDateTime readAt,createdAt;
}
