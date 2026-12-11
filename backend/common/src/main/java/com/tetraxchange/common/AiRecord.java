
package com.tetraxchange.common;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_record")
public class AiRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String conversationId;
    private String requestType;
    private String inputData;
    private String outputData;
    private String modelName;
    private String status;
    private LocalDateTime createdAt;
}
