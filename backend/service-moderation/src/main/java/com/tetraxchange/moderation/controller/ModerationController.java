package com.tetraxchange.moderation.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tetraxchange.common.Result;import com.tetraxchange.moderation.entity.*;import com.tetraxchange.moderation.mapper.*;
import com.tetraxchange.moderation.client.*;import com.tetraxchange.moderation.service.ModerationDecisionDelivery;import org.springframework.transaction.annotation.Transactional;import jakarta.validation.Valid;import jakarta.validation.constraints.*;
import java.time.LocalDateTime;import java.util.*;import org.springframework.http.*;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/moderation")
public class ModerationController {
 private static final Set<String> TARGETS=Set.of("PRODUCT","USER","REVIEW","ACTIVITY");
 private static final Set<String> CATEGORIES=Set.of("SCAM","PROHIBITED_ITEM","MISLEADING_LISTING","HARASSMENT","SPAM","INAPPROPRIATE_CONTENT","OTHER");
 private final ModerationReportRecordMapper reports;private final ModerationActionRecordMapper actions;private final MarketplaceTargetClients.Users users;private final MarketplaceTargetClients.Products products;private final MarketplaceTargetClients.Reviews reviews;private final AiModerationClient ai;private final ModerationDecisionDelivery delivery;
 public ModerationController(ModerationReportRecordMapper r,ModerationActionRecordMapper a,MarketplaceTargetClients.Users u,MarketplaceTargetClients.Products p,MarketplaceTargetClients.Reviews v,AiModerationClient ai,ModerationDecisionDelivery delivery){this.reports=r;this.actions=a;this.users=u;this.products=p;this.reviews=v;this.ai=ai;this.delivery=delivery;}
 public record ReportRequest(@NotBlank String targetType,@NotNull @Positive Long targetId,@NotBlank String category,@NotBlank @Size(max=3000) String description,@Size(max=500) String evidenceReference){}
 
 public record StatusRequest(@NotBlank String status){}
 public record DecisionRequest(@NotBlank @Size(max=1000) String resolution,@Size(max=3000) String adminNotes,String enforcement,String outcome){}
 private Long uid(Jwt j){try{return Long.valueOf(j.getSubject());}catch(Exception e){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);}}
 private ModerationReportRecord get(Long id){var r=reports.selectById(id);if(r==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND);return r;}
 private ModerationReportRecord lock(Long id){var r=reports.selectOne(new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getId,id).last("FOR UPDATE"));if(r==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND);return r;}
 private void audit(Long report,Long admin,String type,String details){var a=new ModerationActionRecord();a.setReportId(report);a.setAdminId(admin);a.setActionType(type);a.setDetails(details);a.setCreatedAt(LocalDateTime.now());actions.insert(a);}
 private void verifyTarget(String type,Long id){try{switch(type){case "USER"->users.find(id);case "PRODUCT"->products.find(id);case "REVIEW"->reviews.find(id);case "ACTIVITY"->{}default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported target type");}}catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Target verification unavailable; report not accepted");}}
 @PostMapping("/Report") public Result<ModerationReportRecord> report(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody ReportRequest q){String t=q.targetType().toUpperCase(),c=q.category().toUpperCase();if(!TARGETS.contains(t)||!CATEGORIES.contains(c))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);verifyTarget(t,q.targetId());Long reporter=uid(jwt);var duplicate=reports.selectOne(new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getReporterId,reporter).eq(ModerationReportRecord::getTargetType,t).eq(ModerationReportRecord::getTargetId,q.targetId()).in(ModerationReportRecord::getStatus,"PENDING","UNDER_REVIEW").last("LIMIT 1"));if(duplicate!=null){duplicate.setAdminNotes(null);duplicate.setAssignedAdminId(null);return Result.success(duplicate);}var r=new ModerationReportRecord();r.setReporterId(reporter);r.setTargetType(t);r.setTargetId(q.targetId());r.setCategory(c);r.setDescription(q.description());r.setEvidenceReference(q.evidenceReference());r.setStatus("PENDING");r.setCreatedAt(LocalDateTime.now());r.setUpdatedAt(r.getCreatedAt());reports.insert(r);return Result.success(r);}
 @GetMapping("/MyReports") public Result<Page<ModerationReportRecord>> mine(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="1") @Min(1) long page,@RequestParam(defaultValue="20") @Min(1) @Max(100) long size){Page<ModerationReportRecord> result=reports.selectPage(new Page<>(page,size),new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getReporterId,uid(jwt)).orderByDesc(ModerationReportRecord::getCreatedAt));result.getRecords().forEach(r->{r.setAdminNotes(null);r.setAssignedAdminId(null);});return Result.success(result);}
 @GetMapping("/Find/{id}") public Result<ModerationReportRecord> find(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id){var r=get(id);if(!r.getReporterId().equals(uid(jwt)))throw new ResponseStatusException(HttpStatus.NOT_FOUND);r.setAdminNotes(null);r.setAssignedAdminId(null);return Result.success(r);}
 @GetMapping("/Admin/Reports") public Result<Page<ModerationReportRecord>> queue(@RequestParam(defaultValue="1") @Min(1) long page,@RequestParam(defaultValue="20") @Min(1) @Max(100) long size,@RequestParam(required=false) String status,@RequestParam(required=false) String category){var q=new LambdaQueryWrapper<ModerationReportRecord>();if(status!=null)q.eq(ModerationReportRecord::getStatus,status.toUpperCase());if(category!=null)q.eq(ModerationReportRecord::getCategory,category.toUpperCase());q.orderByAsc(ModerationReportRecord::getCreatedAt);return Result.success(reports.selectPage(new Page<>(page,size),q));}
 @GetMapping("/Admin/Summary") public Result<Map<String,Object>> summary(){Map<String,Object> m=new LinkedHashMap<>();m.put("pending",reports.selectCount(new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getStatus,"PENDING")));m.put("underReview",reports.selectCount(new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getStatus,"UNDER_REVIEW")));m.put("resolved",reports.selectCount(new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getStatus,"RESOLVED")));m.put("dismissed",reports.selectCount(new LambdaQueryWrapper<ModerationReportRecord>().eq(ModerationReportRecord::getStatus,"DISMISSED")));return Result.success(m);}
 @Transactional @PutMapping("/Admin/{id}/assign") public Result<Boolean> assign(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id){Long admin=uid(jwt);var r=lock(id);if(!Set.of("PENDING","UNDER_REVIEW").contains(r.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Report is closed");r.setAssignedAdminId(admin);r.setStatus("UNDER_REVIEW");r.setUpdatedAt(LocalDateTime.now());reports.updateById(r);audit(id,admin,"ASSIGNED","Assigned to acting administrator");return Result.success(true);}
 @Transactional @PutMapping("/Admin/{id}/status")
 public Result<Boolean> status(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id,@Valid @RequestBody StatusRequest q){
  var r=lock(id);String next=q.status().toUpperCase(java.util.Locale.ROOT),old=r.getStatus();
  if(old.equals(next))return Result.success(true);
  if("PENDING".equals(old)&&"UNDER_REVIEW".equals(next)){
   r.setStatus(next);r.setUpdatedAt(LocalDateTime.now());reports.updateById(r);audit(id,uid(jwt),"STATUS_CHANGED",old+" -> "+next);return Result.success(true);
  }
  if("UNDER_REVIEW".equals(old)&&"DISMISSED".equals(next)){
   return finish(jwt,r,new DecisionRequest("The report was dismissed after review.",null,"NONE","DISMISSED"));
  }
  throw new ResponseStatusException(HttpStatus.CONFLICT,"Use the decision form to close a report");
 }
 @Transactional @PostMapping("/Admin/{id}/decision")
 public Result<Boolean> decision(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id,@Valid @RequestBody DecisionRequest q){
  return finish(jwt,lock(id),q);
 }
 private Result<Boolean> finish(Jwt jwt,ModerationReportRecord r,DecisionRequest q){
  if(!"UNDER_REVIEW".equals(r.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Report must be under review");
  String outcome=q.outcome()==null?"RESOLVED":q.outcome();
  if(!Set.of("RESOLVED","DISMISSED").contains(outcome))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid outcome");
  r.setResolution(q.resolution());r.setAdminNotes(q.adminNotes());r.setStatus(outcome);r.setUpdatedAt(LocalDateTime.now());
  try { delivery.prepare(r,uid(jwt),"Bearer "+jwt.getTokenValue(),q.enforcement()); }
  catch(feign.FeignException e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Moderation enforcement or recipient lookup unavailable; decision not committed",e);}
  if(reports.updateById(r)!=1)throw new IllegalStateException("Report update failed");
  audit(r.getId(),uid(jwt),"DECISION",outcome+": "+q.resolution());return Result.success(true);
 }
 @PostMapping("/Admin/{id}/Analyze") public Result<Map<String,Object>> analyze(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id){var r=get(id);Map<String,Object> body=new HashMap<>();body.put("userId",uid(jwt));body.put("text",r.getDescription());body.put("context","Marketplace moderation report. Target type="+r.getTargetType()+", category="+r.getCategory()+", target id="+r.getTargetId());try{Map<String,Object> result="SCAM".equals(r.getCategory())?ai.detectScam("Bearer "+jwt.getTokenValue(),body):ai.moderate("Bearer "+jwt.getTokenValue(),body);audit(id,uid(jwt),"AI_ADVISORY","AI analysis requested; result is advisory only");return Result.success(result);}catch(Exception e){return Result.success(Map.of("available",false,"message","AI unavailable; continue manual review"));}}
 @GetMapping("/Admin/{id}/History") public Result<List<ModerationActionRecord>> history(@PathVariable Long id){get(id);return Result.success(actions.selectList(new LambdaQueryWrapper<ModerationActionRecord>().eq(ModerationActionRecord::getReportId,id).orderByAsc(ModerationActionRecord::getCreatedAt)).stream().peek(a->{if("NOTIFICATION_PENDING".equals(a.getActionType()))a.setDetails("Notification awaiting delivery");}).toList());}
}