package com.tetraxchange.notification.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("notification")
public class NotificationRecord {
 @TableId(type=IdType.AUTO) private Long id;
 @TableField("recipient_user_id") private Long recipientUserId;
 private String type; private String title; private String message;
 @TableField("reference_type") private String referenceType;
 @TableField("reference_id") private String referenceId;
 @TableField("event_id") private String eventId;
 @TableField("is_read") private Boolean read;
 @TableField("read_at") private LocalDateTime readAt;
 @TableField("created_at") private LocalDateTime createdAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getRecipientUserId(){return recipientUserId;} public void setRecipientUserId(Long v){recipientUserId=v;}
 public String getType(){return type;} public void setType(String v){type=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public String getReferenceType(){return referenceType;} public void setReferenceType(String v){referenceType=v;}
 public String getReferenceId(){return referenceId;} public void setReferenceId(String v){referenceId=v;}
 public String getEventId(){return eventId;} public void setEventId(String v){eventId=v;}
 public Boolean getRead(){return read;} public void setRead(Boolean v){read=v;}
 public LocalDateTime getReadAt(){return readAt;} public void setReadAt(LocalDateTime v){readAt=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}