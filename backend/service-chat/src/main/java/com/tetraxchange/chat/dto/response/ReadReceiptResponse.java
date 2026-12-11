package com.tetraxchange.chat.dto.response;
import lombok.Data;
import java.time.LocalDateTime;
@Data public class ReadReceiptResponse {
 private Long conversationId,readerId,lastReadMessageId;
 private Integer updatedCount;
 private LocalDateTime readAt;
}
