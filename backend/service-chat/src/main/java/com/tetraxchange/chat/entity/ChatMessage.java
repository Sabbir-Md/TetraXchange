package com.tetraxchange.chat.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @TableName("chat_messages")
public class ChatMessage {
 @TableId(type=IdType.AUTO) private Long id;
 private Long conversationId,senderId; private String requestId,content; private Boolean isRead; private LocalDateTime readAt,createdAt;
}
