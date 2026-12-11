package com.tetraxchange.chat.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.chat.entity.Conversation;
import org.apache.ibatis.annotations.*;
public interface ConversationMapper extends BaseMapper<Conversation> {
 @Insert("INSERT INTO chat_conversations(product_id,buyer_id,seller_id) VALUES(#{product},#{buyer},#{seller}) ON DUPLICATE KEY UPDATE id=id")
 int ensure(@Param("product") Long product,@Param("buyer") Long buyer,@Param("seller") Long seller);
 @Select("SELECT * FROM chat_conversations WHERE id=#{id} FOR UPDATE")
 Conversation lock(@Param("id") Long id);
 @Update("UPDATE chat_conversations SET updated_at=CURRENT_TIMESTAMP(6) WHERE id=#{id}")
 int touch(@Param("id") Long id);
}
