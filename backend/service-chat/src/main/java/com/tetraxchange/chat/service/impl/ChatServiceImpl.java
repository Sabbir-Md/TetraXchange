
package com.tetraxchange.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;

import com.tetraxchange.chat.client.ProductClient;
import com.tetraxchange.chat.client.UserClient;
import com.tetraxchange.chat.dto.request.*;
import com.tetraxchange.chat.dto.response.*;
import com.tetraxchange.chat.entity.*;
import com.tetraxchange.chat.mapper.*;
import com.tetraxchange.chat.service.IChatService;
import com.tetraxchange.common.Result;

import feign.FeignException;
import jakarta.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ChatServiceImpl implements IChatService {

 private static final Logger log =
         LoggerFactory.getLogger(ChatServiceImpl.class);

 @Resource
 private ConversationMapper conversations;

 @Resource
 private ChatMessageMapper messages;

 @Resource
 private ProductClient products;

 @Resource
 private UserClient userClient;

 // ==========================================
 // ERROR HANDLING
 // ==========================================

 private ResponseStatusException error(
         HttpStatus status,
         String message
 ) {
  return new ResponseStatusException(status, message);
 }

 // ==========================================
 // CONVERSATION MEMBERSHIP
 // ==========================================

 private Conversation member(
         Long user,
         Long id,
         boolean lock
 ) {

  Conversation conversation = lock
          ? conversations.lock(id)
          : conversations.selectById(id);

  if (
          conversation == null ||
                  !(
                          user.equals(conversation.getBuyerId()) ||
                                  user.equals(conversation.getSellerId())
                  )
  ) {
   throw error(
           HttpStatus.NOT_FOUND,
           "Conversation not found"
   );
  }

  return conversation;
 }

 // ==========================================
 // OWNED CONVERSATIONS
 // ==========================================

 private LambdaQueryWrapper<Conversation> owned(
         Long user
 ) {

  return new LambdaQueryWrapper<Conversation>()
          .and(query -> query
                  .eq(Conversation::getBuyerId, user)
                  .or()
                  .eq(Conversation::getSellerId, user)
          );
 }

 // ==========================================
 // MESSAGES IN A CONVERSATION
 // ==========================================

 private LambdaQueryWrapper<ChatMessage> in(
         Long conversationId
 ) {

  return new LambdaQueryWrapper<ChatMessage>()
          .eq(
                  ChatMessage::getConversationId,
                  conversationId
          );
 }

 // ==========================================
 // MESSAGE VISIBILITY
 // ==========================================

 private LambdaQueryWrapper<ChatMessage> visible(
         Long conversationId,
         Long user
 ) {

  return in(conversationId)

          .apply("""
                        NOT EXISTS (
                            SELECT 1
                            FROM chat_hidden_messages h
                            WHERE h.message_id = chat_messages.id
                              AND h.user_id = {0}
                        )
                        """, user)

          .apply("""
                        NOT EXISTS (
                            SELECT 1
                            FROM chat_hidden_conversations h
                            WHERE h.conversation_id =
                                  chat_messages.conversation_id
                              AND h.user_id = {0}
                              AND chat_messages.created_at
                                  <= h.hidden_at
                        )
                        """, user);
 }

 // ==========================================
 // MESSAGE ACCESS VALIDATION
 // ==========================================

 private ChatMessage accessibleMessage(
         Long user,
         Long messageId
 ) {

  ChatMessage message =
          messages.selectById(messageId);

  if (message == null) {
   throw error(
           HttpStatus.NOT_FOUND,
           "Message not found"
   );
  }

  member(
          user,
          message.getConversationId(),
          true
  );

  ChatMessage visibleMessage = messages.selectOne(
          visible(
                  message.getConversationId(),
                  user
          ).eq(
                  ChatMessage::getId,
                  messageId
          )
  );

  if (visibleMessage == null) {
   throw error(
           HttpStatus.NOT_FOUND,
           "Message not found"
   );
  }

  return visibleMessage;
 }

 // ==========================================
 // MESSAGE RESPONSE
 // ==========================================

 private MessageResponse message(
         ChatMessage message
 ) {

  MessageResponse response =
          new MessageResponse();

  BeanUtils.copyProperties(
          message,
          response
  );

  if (message.getDeletedAt() != null) {
   response.setContent(
           "This message was deleted."
   );
  }

  return response;
 }

 // ==========================================
 // PUBLIC PARTICIPANT PROFILE
 // ==========================================

 private void populateParticipantProfile(
         ConversationResponse response
 ) {

  Long otherUserId =
          response.getOtherUserId();

  if (otherUserId == null) {
   return;
  }

  // Role within the current conversation

  response.setOtherUserRole(
          otherUserId.equals(response.getBuyerId())
                  ? "BUYER"
                  : "SELLER"
  );

  try {

   Result<JsonNode> result =
           userClient.getPublicProfile(otherUserId);

   if (
           result == null ||
                   result.getCode() != 200 ||
                   result.getData() == null ||
                   !result.getData().isObject()
   ) {
    return;
   }

   JsonNode profile = result.getData();

   response.setOtherUserFirstName(
           profile.path("firstName").asText("")
   );

   response.setOtherUserLastName(
           profile.path("lastName").asText("")
   );

   response.setOtherUsername(
           profile.path("username").asText("")
   );

   response.setOtherUserAvatarUrl(
           profile.path("avatarUrl").asText("")
   );

  } catch (FeignException exception) {

   // A profile service failure should not
   // prevent users from accessing conversations.

   log.warn(
           "Unable to load chat participant profile: {}. Status: {}",
           otherUserId,
           exception.status()
   );
  }
 }

 // ==========================================
 // CONVERSATION RESPONSE
 // ==========================================

 private ConversationResponse response(
         Conversation conversation,
         Long user
 ) {

  ConversationResponse response =
          new ConversationResponse();

  BeanUtils.copyProperties(
          conversation,
          response
  );

  response.setOtherUserId(
          user.equals(conversation.getBuyerId())
                  ? conversation.getSellerId()
                  : conversation.getBuyerId()
  );

  ChatMessage last = messages.selectOne(
          visible(conversation.getId(), user)
                  .orderByDesc(ChatMessage::getId)
                  .last("LIMIT 1")
  );

  if (last != null) {

   response.setLastMessage(
           last.getDeletedAt() != null
                   ? "This message was deleted."
                   : last.getContent()
   );

   response.setLastSenderId(
           last.getSenderId()
   );

   response.setLastMessageAt(
           last.getCreatedAt()
   );
  }

  response.setUnreadCount(
          messages.selectCount(
                  visible(conversation.getId(), user)
                          .ne(
                                  ChatMessage::getSenderId,
                                  user
                          )
                          .eq(
                                  ChatMessage::getIsRead,
                                  false
                          )
                          .isNull(
                                  ChatMessage::getDeletedAt
                          )
          )
  );

  // Populate participant name, username,
  // avatar and conversation role.

  populateParticipantProfile(response);

  return response;
 }

 // ==========================================
 // CREATE CONVERSATION
 // ==========================================

 @Override
 @Transactional
 public ConversationResponse create(
         Long user,
         CreateConversationRequest request
 ) {

  Result<JsonNode> result;

  try {

   result = products.getProductById(
           request.getProductId()
   );

  } catch (FeignException exception) {

   throw error(
           exception.status() == 404
                   ? HttpStatus.NOT_FOUND
                   : HttpStatus.SERVICE_UNAVAILABLE,
           "Product unavailable"
   );
  }

  if (
          result == null ||
                  result.getCode() != 200 ||
                  result.getData() == null
  ) {
   throw error(
           HttpStatus.BAD_GATEWAY,
           "Invalid product response"
   );
  }

  JsonNode seller =
          result.getData().path("sellerId");

  if (
          !seller.isIntegralNumber() ||
                  !seller.canConvertToLong() ||
                  seller.asLong() <= 0
  ) {
   throw error(
           HttpStatus.BAD_GATEWAY,
           "Invalid seller"
   );
  }

  if (user.equals(seller.asLong())) {
   throw error(
           HttpStatus.BAD_REQUEST,
           "Cannot chat with yourself"
   );
  }

  conversations.ensure(
          request.getProductId(),
          user,
          seller.asLong()
  );

  Conversation conversation =
          conversations.selectOne(
                  new LambdaQueryWrapper<Conversation>()
                          .eq(
                                  Conversation::getProductId,
                                  request.getProductId()
                          )
                          .eq(
                                  Conversation::getBuyerId,
                                  user
                          )
                          .eq(
                                  Conversation::getSellerId,
                                  seller.asLong()
                          )
          );

  return response(conversation, user);
 }

 // ==========================================
 // LIST CONVERSATIONS
 // ==========================================

 @Override
 public List<ConversationResponse> list(
         Long user
 ) {

  return conversations.selectList(

                  owned(user)

                          .apply("""
                                        (
                                            NOT EXISTS (
                                                SELECT 1
                                                FROM chat_hidden_conversations h
                                                WHERE h.conversation_id =
                                                      chat_conversations.id
                                                  AND h.user_id = {0}
                                            )
                                            OR EXISTS (
                                                SELECT 1
                                                FROM chat_messages m
                                                JOIN chat_hidden_conversations h
                                                  ON h.conversation_id =
                                                     m.conversation_id
                                                 AND h.user_id = {0}
                                                WHERE m.conversation_id =
                                                      chat_conversations.id
                                                  AND m.created_at > h.hidden_at
                                                  AND NOT EXISTS (
                                                      SELECT 1
                                                      FROM chat_hidden_messages hm
                                                      WHERE hm.message_id = m.id
                                                        AND hm.user_id = {0}
                                                  )
                                            )
                                        )
                                        """, user)

                          .orderByDesc(
                                  Conversation::getUpdatedAt,
                                  Conversation::getId
                          )

                          .last("LIMIT 100")

          ).stream()
          .map(conversation ->
                  response(conversation, user)
          )
          .toList();
 }

 // ==========================================
 // CONVERSATION DETAILS
 // ==========================================

 @Override
 public ConversationResponse detail(
         Long user,
         Long id
 ) {

  return response(
          member(user, id, false),
          user
  );
 }

 // ==========================================
 // MESSAGE HISTORY
 // ==========================================

 @Override
 public List<MessageResponse> history(
         Long user,
         Long id,
         Long before,
         int size
 ) {

  member(user, id, false);

  if (
          size < 1 ||
                  size > 100 ||
                  (before != null && before <= 0)
  ) {
   throw error(
           HttpStatus.BAD_REQUEST,
           "Invalid pagination"
   );
  }

  List<MessageResponse> result =
          new ArrayList<>(

                  messages.selectList(

                                  visible(id, user)

                                          .lt(
                                                  before != null,
                                                  ChatMessage::getId,
                                                  before
                                          )

                                          .orderByDesc(
                                                  ChatMessage::getId
                                          )

                                          .last("LIMIT " + size)

                          ).stream()
                          .map(this::message)
                          .toList()
          );

  Collections.reverse(result);

  return result;
 }

 // ==========================================
 // SEND MESSAGE
 // ==========================================

 @Override
 @Transactional
 public MessageResponse send(
         Long user,
         SendMessageRequest request
 ) {

  member(
          user,
          request.getConversationId(),
          true
  );

  if (request.getContent() == null) {
   throw error(
           HttpStatus.BAD_REQUEST,
           "Invalid message"
   );
  }

  String content =
          request.getContent().strip();

  if (
          content.isBlank() ||
                  content.length() > 2000
  ) {
   throw error(
           HttpStatus.BAD_REQUEST,
           "Invalid message"
   );
  }

  String key =
          request.getRequestId().toString();

  ChatMessage old = messages.selectOne(

          new LambdaQueryWrapper<ChatMessage>()

                  .eq(
                          ChatMessage::getSenderId,
                          user
                  )

                  .eq(
                          ChatMessage::getRequestId,
                          key
                  )
  );

  if (old != null) {

   if (
           !old.getConversationId().equals(
                   request.getConversationId()
           ) ||
                   old.getEditedAt() != null ||
                   old.getDeletedAt() != null ||
                   !old.getContent().equals(content)
   ) {
    throw error(
            HttpStatus.CONFLICT,
            "Request ID already used"
    );
   }

   return message(
           accessibleMessage(user, old.getId())
   );
  }

  ChatMessage message = new ChatMessage();

  message.setConversationId(
          request.getConversationId()
  );

  message.setSenderId(user);
  message.setRequestId(key);
  message.setContent(content);
  message.setIsRead(false);
  message.setCreatedAt(LocalDateTime.now());

  messages.insert(message);

  conversations.touch(
          message.getConversationId()
  );

  return message(message);
 }

 // ==========================================
 // EDIT MESSAGE — 10 MINUTE LIMIT
 // ==========================================

 @Override
 @Transactional
 public MessageResponse editMessage(
         Long user,
         Long messageId,
         EditMessageRequest request
 ) {

  ChatMessage message =
          accessibleMessage(user, messageId);

  if (!user.equals(message.getSenderId())) {
   throw error(
           HttpStatus.FORBIDDEN,
           "You can only edit your own messages"
   );
  }

  if (message.getDeletedAt() != null) {
   throw error(
           HttpStatus.CONFLICT,
           "Deleted messages cannot be edited"
   );
  }

  if (
          request == null ||
                  request.getContent() == null
  ) {
   throw error(
           HttpStatus.BAD_REQUEST,
           "Invalid message"
   );
  }

  String content =
          request.getContent().strip();

  if (
          content.isBlank() ||
                  content.length() > 2000
  ) {
   throw error(
           HttpStatus.BAD_REQUEST,
           "Invalid message"
   );
  }

  int updated = messages.editMessage(
          messageId,
          user,
          content
  );

  if (updated == 0) {
   throw error(
           HttpStatus.CONFLICT,
           "Messages can only be edited within 10 minutes"
   );
  }

  return message(
          messages.selectById(messageId)
  );
 }

 // ==========================================
 // DELETE MESSAGE FOR ME
 // ==========================================

 @Override
 @Transactional
 public void deleteMessageForMe(
         Long user,
         Long messageId
 ) {

  accessibleMessage(user, messageId);

  messages.hideMessage(
          messageId,
          user
  );
 }

 // ==========================================
 // DELETE MESSAGE FOR EVERYONE
 // ==========================================

 @Override
 @Transactional
 public MessageResponse deleteMessageForEveryone(
         Long user,
         Long messageId
 ) {

  ChatMessage message =
          accessibleMessage(user, messageId);

  if (!user.equals(message.getSenderId())) {
   throw error(
           HttpStatus.FORBIDDEN,
           "You can only delete your own messages for everyone"
   );
  }

  if (message.getDeletedAt() != null) {
   return message(message);
  }

  int updated = messages.deleteForEveryone(
          messageId,
          user
  );

  if (updated == 0) {
   throw error(
           HttpStatus.CONFLICT,
           "Messages can only be deleted for everyone within 10 minutes"
   );
  }

  return message(
          messages.selectById(messageId)
  );
 }

 // ==========================================
 // DELETE CONVERSATION FOR ME
 // ==========================================

 @Override
 @Transactional
 public void deleteConversation(
         Long user,
         Long conversationId
 ) {

  member(
          user,
          conversationId,
          true
  );

  messages.hideConversation(
          conversationId,
          user
  );
 }

 // ==========================================
 // MARK MESSAGES AS READ
 // ==========================================

 @Override
 @Transactional
 public ReadReceiptResponse read(
         Long user,
         Long id
 ) {

  member(user, id, true);

  ChatMessage last = messages.selectOne(

          visible(id, user)

                  .ne(
                          ChatMessage::getSenderId,
                          user
                  )

                  .isNull(
                          ChatMessage::getDeletedAt
                  )

                  .orderByDesc(
                          ChatMessage::getId
                  )

                  .last("LIMIT 1")
  );

  LocalDateTime at = LocalDateTime.now();

  long lastId = last == null
          ? 0
          : last.getId();

  int count = messages.markRead(
          id,
          user,
          lastId,
          at
  );

  ReadReceiptResponse response =
          new ReadReceiptResponse();

  response.setConversationId(id);
  response.setReaderId(user);
  response.setLastReadMessageId(lastId);
  response.setUpdatedCount(count);
  response.setReadAt(at);

  return response;
 }

 // ==========================================
 // TOTAL UNREAD MESSAGES
 // ==========================================

 @Override
 public long unread(Long user) {

  List<Long> ids = conversations.selectList(

                  owned(user)
                          .select(Conversation::getId)

          ).stream()
          .map(Conversation::getId)
          .toList();

  if (ids.isEmpty()) {
   return 0;
  }

  return messages.selectCount(

          new LambdaQueryWrapper<ChatMessage>()

                  .in(
                          ChatMessage::getConversationId,
                          ids
                  )

                  .ne(
                          ChatMessage::getSenderId,
                          user
                  )

                  .eq(
                          ChatMessage::getIsRead,
                          false
                  )

                  .isNull(
                          ChatMessage::getDeletedAt
                  )

                  .apply("""
                                NOT EXISTS (
                                    SELECT 1
                                    FROM chat_hidden_messages h
                                    WHERE h.message_id =
                                          chat_messages.id
                                      AND h.user_id = {0}
                                )
                                """, user)

                  .apply("""
                                NOT EXISTS (
                                    SELECT 1
                                    FROM chat_hidden_conversations h
                                    WHERE h.conversation_id =
                                          chat_messages.conversation_id
                                      AND h.user_id = {0}
                                      AND chat_messages.created_at
                                          <= h.hidden_at
                                )
                                """, user)
  );
 }
}
