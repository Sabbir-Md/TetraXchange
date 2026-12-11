package com.tetraxchange.chat.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data public class CreateConversationRequest { @NotNull @Positive private Long productId; }
