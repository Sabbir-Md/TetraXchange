package com.tetraxchange.chat.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.chat.entity.ChatMessage;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
 @Update("UPDATE chat_messages SET is_read=1,read_at=#{at} WHERE conversation_id=#{id} AND sender_id<>#{reader} AND is_read=0 AND id<=#{last}")
 int markRead(@Param("id") Long id,@Param("reader") Long reader,@Param("last") Long last,@Param("at") LocalDateTime at);
}
