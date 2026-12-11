package com.tetraxchange.chat.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.UUID;
@Data public class SendMessageRequest {
 @NotNull @Positive private Long conversationId;
 @NotNull private UUID requestId;
 @NotBlank @Size(max=2000) private String content;
}
