package com.tetraxchange.moderation.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("moderation_action")
public class ModerationActionRecord {
 @TableId(type=IdType.AUTO) private Long id;
 @TableField("report_id") private Long reportId;
 @TableField("admin_id") private Long adminId;
 @TableField("action_type") private String actionType;
 private String details;
 @TableField("created_at") private LocalDateTime createdAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReportId(){return reportId;} public void setReportId(Long v){reportId=v;}
 public Long getAdminId(){return adminId;} public void setAdminId(Long v){adminId=v;}
 public String getActionType(){return actionType;} public void setActionType(String v){actionType=v;}
 public String getDetails(){return details;} public void setDetails(String v){details=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}