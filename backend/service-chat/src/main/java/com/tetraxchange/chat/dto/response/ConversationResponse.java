
package com.tetraxchange.chat.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationResponse {

 // ==========================================
 // CONVERSATION INFORMATION
 // ==========================================

 private Long id;
 private Long productId;

 private Long buyerId;
 private Long sellerId;

 // ==========================================
 // OTHER PARTICIPANT
 // ==========================================

 private Long otherUserId;

 private String otherUserFirstName;
 private String otherUserLastName;
 private String otherUsername;
 private String otherUserAvatarUrl;
 private String otherUserRole;

 // ==========================================
 // RECENT MESSAGE INFORMATION
 // ==========================================

 private Long lastSenderId;
 private String lastMessage;
 private LocalDateTime lastMessageAt;

 // ==========================================
 // UNREAD MESSAGES
 // ==========================================

 private Long unreadCount;

 // ==========================================
 // TIMESTAMPS
 // ==========================================

 private LocalDateTime createdAt;
 private LocalDateTime updatedAt;
}
