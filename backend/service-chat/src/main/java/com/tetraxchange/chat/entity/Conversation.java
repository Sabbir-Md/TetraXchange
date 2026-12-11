package com.tetraxchange.chat.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @TableName("chat_conversations")
public class Conversation {
 @TableId(type=IdType.AUTO) private Long id;
 private Long productId,buyerId,sellerId; private LocalDateTime createdAt,updatedAt;
}
