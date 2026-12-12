
package com.tetraxchange.chat.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResponse {

 private Long id;

 private Long conversationId;

 private Long senderId;

 private String requestId;

 private String content;

 private Boolean isRead;

 private LocalDateTime readAt;

 private LocalDateTime createdAt;

 private LocalDateTime editedAt;

 private LocalDateTime deletedAt;
}