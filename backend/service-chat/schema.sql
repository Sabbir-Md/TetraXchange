USE tetraxchange;
CREATE TABLE IF NOT EXISTS chat_conversations (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 product_id BIGINT NOT NULL,buyer_id BIGINT NOT NULL,seller_id BIGINT NOT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 UNIQUE KEY uk_chat_conversation(product_id,buyer_id,seller_id),
 INDEX idx_chat_buyer(buyer_id),INDEX idx_chat_seller(seller_id),INDEX idx_chat_updated(updated_at),
 CONSTRAINT chk_chat_participants CHECK(buyer_id<>seller_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS chat_messages (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,conversation_id BIGINT NOT NULL,sender_id BIGINT NOT NULL,
 request_id CHAR(36) NOT NULL,content VARCHAR(2000) NOT NULL,
 is_read TINYINT(1) NOT NULL DEFAULT 0,read_at DATETIME(6) NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 UNIQUE KEY uk_chat_message_request(sender_id,request_id),
 INDEX idx_chat_message_history(conversation_id,id),INDEX idx_chat_unread(conversation_id,is_read,sender_id),
 CONSTRAINT fk_chat_message_conversation FOREIGN KEY(conversation_id) REFERENCES chat_conversations(id),
 CONSTRAINT chk_chat_message_read CHECK(is_read IN(0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
