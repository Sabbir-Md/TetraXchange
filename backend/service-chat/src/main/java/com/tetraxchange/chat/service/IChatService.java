
package com.tetraxchange.chat.service;

import com.tetraxchange.chat.dto.request.*;
import com.tetraxchange.chat.dto.response.*;

import java.util.List;

public interface IChatService {

 // Conversation management

 ConversationResponse create(
         Long user,
         CreateConversationRequest request
 );

 List<ConversationResponse> list(Long user);

 ConversationResponse detail(Long user, Long id);

 // Message management

 List<MessageResponse> history(
         Long user,
         Long id,
         Long before,
         int size
 );

 MessageResponse send(
         Long user,
         SendMessageRequest request
 );

 // Message editing

 MessageResponse editMessage(
         Long user,
         Long messageId,
         EditMessageRequest request
 );

 // Message deletion

 void deleteMessageForMe(
         Long user,
         Long messageId
 );

 MessageResponse deleteMessageForEveryone(
         Long user,
         Long messageId
 );

 // Conversation deletion

 void deleteConversation(
         Long user,
         Long conversationId
 );

 // Read receipts

 ReadReceiptResponse read(
         Long user,
         Long id
 );

 long unread(Long user);
}