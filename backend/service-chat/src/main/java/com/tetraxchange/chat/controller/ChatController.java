
package com.tetraxchange.chat.controller;

import com.tetraxchange.chat.dto.request.*;
import com.tetraxchange.chat.dto.response.*;
import com.tetraxchange.chat.service.*;
import com.tetraxchange.common.Result;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

 @Resource
 private IChatService chat;

 @Resource
 private AuthenticatedUserService users;

 @Resource
 private SimpMessagingTemplate broker;

 // ==========================================
 // CREATE CONVERSATION
 // ==========================================

 @PostMapping("/conversations")
 public Result<ConversationResponse> create(
         @AuthenticationPrincipal Jwt jwt,
         @Valid @RequestBody CreateConversationRequest request
 ) {

  return Result.success(
          chat.create(
                  users.resolveUserId(jwt),
                  request
          )
  );
 }

 // ==========================================
 // LIST CONVERSATIONS
 // ==========================================

 @GetMapping("/conversations")
 public Result<List<ConversationResponse>> list(
         @AuthenticationPrincipal Jwt jwt
 ) {

  return Result.success(
          chat.list(users.resolveUserId(jwt))
  );
 }

 // ==========================================
 // CONVERSATION DETAILS
 // ==========================================

 @GetMapping("/conversations/{id}")
 public Result<ConversationResponse> detail(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("id") Long id
 ) {

  return Result.success(
          chat.detail(
                  users.resolveUserId(jwt),
                  id
          )
  );
 }

 // ==========================================
 // MESSAGE HISTORY
 // ==========================================

 @GetMapping("/conversations/{id}/messages")
 public Result<List<MessageResponse>> history(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("id") Long id,
         @RequestParam(
                 value = "before",
                 required = false
         ) Long before,
         @RequestParam(
                 value = "size",
                 defaultValue = "50"
         ) int size
 ) {

  return Result.success(
          chat.history(
                  users.resolveUserId(jwt),
                  id,
                  before,
                  size
          )
  );
 }

 // ==========================================
 // EDIT MESSAGE
 // ==========================================

 @PatchMapping("/messages/{messageId}")
 public Result<MessageResponse> editMessage(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("messageId") Long messageId,
         @Valid @RequestBody EditMessageRequest request
 ) {

  Long user = users.resolveUserId(jwt);

  MessageResponse message = chat.editMessage(
          user,
          messageId,
          request
  );

  ConversationResponse conversation = chat.detail(
          user,
          message.getConversationId()
  );

  Map<String, Object> event = Map.of(
          "type", "MESSAGE_EDITED",
          "conversationId", message.getConversationId(),
          "messageId", message.getId()
  );

  publishChange(user, event);

  publishChange(
          conversation.getOtherUserId(),
          event
  );

  return Result.success(message);
 }

 // ==========================================
 // DELETE MESSAGE FOR ME
 // ==========================================

 @DeleteMapping("/messages/{messageId}/me")
 public Result<Boolean> deleteMessageForMe(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("messageId") Long messageId
 ) {

  Long user = users.resolveUserId(jwt);

  chat.deleteMessageForMe(
          user,
          messageId
  );

  publishChange(
          user,
          Map.of(
                  "type", "MESSAGE_HIDDEN",
                  "messageId", messageId
          )
  );

  return Result.success(true);
 }

 // ==========================================
 // DELETE MESSAGE FOR EVERYONE
 // ==========================================

 @DeleteMapping("/messages/{messageId}/everyone")
 public Result<MessageResponse> deleteMessageForEveryone(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("messageId") Long messageId
 ) {

  Long user = users.resolveUserId(jwt);

  MessageResponse message =
          chat.deleteMessageForEveryone(
                  user,
                  messageId
          );

  ConversationResponse conversation = chat.detail(
          user,
          message.getConversationId()
  );

  Map<String, Object> event = Map.of(
          "type", "MESSAGE_DELETED",
          "conversationId", message.getConversationId(),
          "messageId", message.getId()
  );

  publishChange(user, event);

  publishChange(
          conversation.getOtherUserId(),
          event
  );

  return Result.success(message);
 }

 // ==========================================
 // DELETE CONVERSATION FOR ME
 // ==========================================

 @DeleteMapping("/conversations/{id}")
 public Result<Boolean> deleteConversation(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("id") Long id
 ) {

  Long user = users.resolveUserId(jwt);

  chat.deleteConversation(user, id);

  publishChange(
          user,
          Map.of(
                  "type", "CONVERSATION_HIDDEN",
                  "conversationId", id
          )
  );

  return Result.success(true);
 }

 // ==========================================
 // MARK MESSAGES AS READ
 // ==========================================

 @PutMapping("/conversations/{id}/read")
 public Result<ReadReceiptResponse> read(
         @AuthenticationPrincipal Jwt jwt,
         @PathVariable("id") Long id
 ) {

  Long user = users.resolveUserId(jwt);

  ConversationResponse conversation =
          chat.detail(user, id);

  ReadReceiptResponse receipt =
          chat.read(user, id);

  broker.convertAndSendToUser(
          conversation.getOtherUserId().toString(),
          "/queue/chat/read",
          receipt
  );

  broker.convertAndSendToUser(
          user.toString(),
          "/queue/chat/read",
          receipt
  );

  return Result.success(receipt);
 }

 // ==========================================
 // UNREAD MESSAGE COUNT
 // ==========================================

 @GetMapping("/unread-count")
 public Result<Long> unread(
         @AuthenticationPrincipal Jwt jwt
 ) {

  return Result.success(
          chat.unread(users.resolveUserId(jwt))
  );
 }

 // ==========================================
 // WEBSOCKET CHANGE NOTIFICATION
 // ==========================================

 private void publishChange(
         Long userId,
         Map<String, Object> event
 ) {

  try {

   broker.convertAndSendToUser(
           userId.toString(),
           "/queue/chat/changes",
           event
   );

  } catch (RuntimeException exception) {

   // The database operation has already completed.
   // Clients can recover by refreshing chat history.

   org.slf4j.LoggerFactory
           .getLogger(ChatController.class)
           .warn(
                   "Unable to publish chat change notification",
                   exception
           );
  }
 }
}