package com.tetraxchange.moderation.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("moderation_report")
public class ModerationReportRecord {
 @TableId(type=IdType.AUTO) private Long id;
 @TableField("reporter_id") private Long reporterId;
 @TableField("target_type") private String targetType;
 @TableField("target_id") private Long targetId;
 private String category; private String description;
 @TableField("evidence_reference") private String evidenceReference;
 private String status;
 @TableField("assigned_admin_id") private Long assignedAdminId;
 private String resolution;
 @TableField("admin_notes") private String adminNotes;
 @TableField("created_at") private LocalDateTime createdAt;
 @TableField("updated_at") private LocalDateTime updatedAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReporterId(){return reporterId;} public void setReporterId(Long v){reporterId=v;}
 public String getTargetType(){return targetType;} public void setTargetType(String v){targetType=v;}
 public Long getTargetId(){return targetId;} public void setTargetId(Long v){targetId=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getEvidenceReference(){return evidenceReference;} public void setEvidenceReference(String v){evidenceReference=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Long getAssignedAdminId(){return assignedAdminId;} public void setAssignedAdminId(Long v){assignedAdminId=v;}
 public String getResolution(){return resolution;} public void setResolution(String v){resolution=v;}
 public String getAdminNotes(){return adminNotes;} public void setAdminNotes(String v){adminNotes=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
 public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}