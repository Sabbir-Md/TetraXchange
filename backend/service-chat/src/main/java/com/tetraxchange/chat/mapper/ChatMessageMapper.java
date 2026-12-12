
package com.tetraxchange.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.chat.entity.ChatMessage;

import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

public interface ChatMessageMapper
        extends BaseMapper<ChatMessage> {

 // ==========================================
 // READ RECEIPTS
 // ==========================================

 @Update("""
        UPDATE chat_messages m
        SET m.is_read = 1,
            m.read_at = #{at}
        WHERE m.conversation_id = #{id}
          AND m.sender_id <> #{reader}
          AND m.is_read = 0
          AND m.deleted_at IS NULL
          AND m.id <= #{last}
          AND NOT EXISTS (
              SELECT 1
              FROM chat_hidden_messages h
              WHERE h.message_id = m.id
                AND h.user_id = #{reader}
          )
          AND NOT EXISTS (
              SELECT 1
              FROM chat_hidden_conversations h
              WHERE h.conversation_id = m.conversation_id
                AND h.user_id = #{reader}
                AND m.created_at <= h.hidden_at
          )
        """)
 int markRead(
         @Param("id") Long id,
         @Param("reader") Long reader,
         @Param("last") Long last,
         @Param("at") LocalDateTime at
 );

 // ==========================================
 // MESSAGE EDITING
 // ==========================================

 @Update("""
        UPDATE chat_messages
        SET content = #{content},
            edited_at = CURRENT_TIMESTAMP(6)
        WHERE id = #{messageId}
          AND sender_id = #{userId}
          AND deleted_at IS NULL
          AND created_at <= CURRENT_TIMESTAMP(6)
          AND created_at >=
              CURRENT_TIMESTAMP(6) - INTERVAL 10 MINUTE
        """)
 int editMessage(
         @Param("messageId") Long messageId,
         @Param("userId") Long userId,
         @Param("content") String content
 );

 // ==========================================
 // DELETE MESSAGE FOR EVERYONE
 // ==========================================

 @Update("""
        UPDATE chat_messages
        SET deleted_at = CURRENT_TIMESTAMP(6)
        WHERE id = #{messageId}
          AND sender_id = #{userId}
          AND deleted_at IS NULL
          AND created_at <= CURRENT_TIMESTAMP(6)
          AND created_at >=
              CURRENT_TIMESTAMP(6) - INTERVAL 10 MINUTE
        """)
 int deleteForEveryone(
         @Param("messageId") Long messageId,
         @Param("userId") Long userId
 );

 // ==========================================
 // DELETE MESSAGE FOR CURRENT USER
 // ==========================================

 @Insert("""
        INSERT INTO chat_hidden_messages (
            message_id,
            user_id,
            hidden_at
        )
        VALUES (
            #{messageId},
            #{userId},
            CURRENT_TIMESTAMP(6)
        )
        ON DUPLICATE KEY UPDATE
            hidden_at = CURRENT_TIMESTAMP(6)
        """)
 int hideMessage(
         @Param("messageId") Long messageId,
         @Param("userId") Long userId
 );

 // ==========================================
 // DELETE CONVERSATION FOR CURRENT USER
 // ==========================================

 @Insert("""
        INSERT INTO chat_hidden_conversations (
            conversation_id,
            user_id,
            hidden_at
        )
        VALUES (
            #{conversationId},
            #{userId},
            CURRENT_TIMESTAMP(6)
        )
        ON DUPLICATE KEY UPDATE
            hidden_at = CURRENT_TIMESTAMP(6)
        """)
 int hideConversation(
         @Param("conversationId") Long conversationId,
         @Param("userId") Long userId
 );
}
