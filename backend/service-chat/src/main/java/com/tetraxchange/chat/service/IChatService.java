package com.tetraxchange.chat.service;
import com.tetraxchange.chat.dto.request.*;
import com.tetraxchange.chat.dto.response.*;
import java.util.List;
public interface IChatService {
 ConversationResponse create(Long user,CreateConversationRequest request);
 List<ConversationResponse> list(Long user);
 ConversationResponse detail(Long user,Long id);
 List<MessageResponse> history(Long user,Long id,Long before,int size);
 MessageResponse send(Long user,SendMessageRequest request);
 ReadReceiptResponse read(Long user,Long id);
 long unread(Long user);
}
