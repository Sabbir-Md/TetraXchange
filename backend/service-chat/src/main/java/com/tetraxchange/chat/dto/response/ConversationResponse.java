package com.tetraxchange.chat.dto.response;
import lombok.Data;
import java.time.LocalDateTime;
@Data public class ConversationResponse {
 private Long id,productId,buyerId,sellerId,otherUserId,lastSenderId,unreadCount;
 private String lastMessage;
 private LocalDateTime lastMessageAt,createdAt,updatedAt;
}
