package com.tetraxchange.notification.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tetraxchange.common.Result;
import com.tetraxchange.notification.entity.NotificationRecord;
import com.tetraxchange.notification.mapper.NotificationRecordMapper;
import com.tetraxchange.notification.client.UserProfileClient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
@RestController @RequestMapping("/notifications") @Validated
public class NotificationController {
 private static final Set<String> TYPES=Set.of("ACCOUNT_ACTIVITY","ORDER_CREATED","ORDER_STATUS_CHANGED","ORDER_CANCELLED","DELIVERY_UPDATE","TRADING_REQUEST","TRADING_ACCEPTED","TRADING_REJECTED","TRADING_COMPLETED","CHAT_MESSAGE","REVIEW_ACTIVITY","MODERATION_DECISION","SYSTEM_ANNOUNCEMENT");
 private final NotificationRecordMapper mapper;
 private final UserProfileClient users;
 private final com.tetraxchange.notification.service.AuthenticatedUserService authenticatedUsers;
 @Value("${notification.internal.shared-secret:}") private String internalSecret;
 public NotificationController(NotificationRecordMapper mapper,UserProfileClient users,com.tetraxchange.notification.service.AuthenticatedUserService authenticatedUsers){this.mapper=mapper;this.users=users;this.authenticatedUsers=authenticatedUsers;}
 public record EventRequest(@NotNull Long recipientUserId,@NotBlank String type,@NotBlank @Size(max=120) String title,@NotBlank @Size(max=2000) String message,@Size(max=60) String referenceType,@Size(max=128) String referenceId,@NotBlank @Size(max=128) String eventId){}
 public record AnnouncementRequest(@NotEmpty List<@NotNull Long> recipientUserIds,@NotBlank @Size(max=120) String title,@NotBlank @Size(max=2000) String message){}
 private Long me(Jwt jwt){return authenticatedUsers.resolveUserId(jwt);}
 private void validateType(String type){if(!TYPES.contains(type))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported notification type");}
 private NotificationRecord create(EventRequest r){validateType(r.type()); NotificationRecord n=new NotificationRecord();n.setRecipientUserId(r.recipientUserId());n.setType(r.type());n.setTitle(r.title());n.setMessage(r.message());n.setReferenceType(r.referenceType());n.setReferenceId(r.referenceId());n.setEventId(r.eventId());n.setIsRead(false);n.setCreatedAt(LocalDateTime.now());try{mapper.insert(n);}catch(DuplicateKeyException e){return mapper.selectOne(new LambdaQueryWrapper<NotificationRecord>().eq(NotificationRecord::getRecipientUserId,r.recipientUserId()).eq(NotificationRecord::getEventId,r.eventId()).last("LIMIT 1"));}return n;}
 @PostMapping("/internal/events") public Result<NotificationRecord> internal(@RequestHeader(value="X-Internal-Service-Key",required=false) String key,@Valid @RequestBody EventRequest r){if(!StringUtils.hasText(internalSecret))throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Internal service authentication is not configured");if(!internalSecret.equals(key))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);return Result.success(create(r));}
 @GetMapping("/MyNotifications") public Result<Page<NotificationRecord>> mine(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="1") @Min(1) long page,@RequestParam(defaultValue="20") @Min(1) @Max(100) long size,@RequestParam(required=false) String type){return Result.success(list(me(jwt),page,size,type,false));}
 @GetMapping("/Unread") public Result<Page<NotificationRecord>> unread(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="1") @Min(1) long page,@RequestParam(defaultValue="20") @Min(1) @Max(100) long size,@RequestParam(required=false) String type){return Result.success(list(me(jwt),page,size,type,true));}
 private Page<NotificationRecord> list(Long uid,long p,long s,String type,boolean unread){LambdaQueryWrapper<NotificationRecord> q=new LambdaQueryWrapper<NotificationRecord>().eq(NotificationRecord::getRecipientUserId,uid);if(unread)q.eq(NotificationRecord::getIsRead,false);if(StringUtils.hasText(type)){validateType(type);q.eq(NotificationRecord::getType,type);}q.orderByDesc(NotificationRecord::getCreatedAt);return mapper.selectPage(new Page<>(p,s),q);}
 @GetMapping("/UnreadCount") public Result<Long> unreadCount(@AuthenticationPrincipal Jwt jwt){return Result.success(mapper.selectCount(new LambdaQueryWrapper<NotificationRecord>().eq(NotificationRecord::getRecipientUserId,me(jwt)).eq(NotificationRecord::getIsRead,false)));}
 @PutMapping("/{id}/read") public Result<Boolean> read(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id){return Result.success(mapper.update(null,new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<NotificationRecord>().eq(NotificationRecord::getId,id).eq(NotificationRecord::getRecipientUserId,me(jwt)).eq(NotificationRecord::getIsRead,false).set(NotificationRecord::getIsRead,true).set(NotificationRecord::getReadAt,LocalDateTime.now()))>0);}
 @PutMapping("/ReadAll") public Result<Integer> readAll(@AuthenticationPrincipal Jwt jwt){return Result.success(mapper.update(null,new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<NotificationRecord>().eq(NotificationRecord::getRecipientUserId,me(jwt)).eq(NotificationRecord::getIsRead,false).set(NotificationRecord::getIsRead,true).set(NotificationRecord::getReadAt,LocalDateTime.now())));}
 @DeleteMapping("/{id}") public Result<Boolean> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id){return Result.success(mapper.delete(new LambdaQueryWrapper<NotificationRecord>().eq(NotificationRecord::getId,id).eq(NotificationRecord::getRecipientUserId,me(jwt)))>0);}
 @PostMapping("/admin/announcements") public Result<Integer> announce(@Valid @RequestBody AnnouncementRequest r){int count=0;for(Long uid:new LinkedHashSet<>(r.recipientUserIds())){if(uid<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);try{Map<String,Object> profile=users.findPublicProfile(uid);if(profile==null||profile.get("data")==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown announcement recipient");}catch(ResponseStatusException ex){throw ex;}catch(Exception ex){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"User Service profile lookup unavailable");}EventRequest e=new EventRequest(uid,"SYSTEM_ANNOUNCEMENT",r.title(),r.message(),"SYSTEM",null,"announcement:"+UUID.randomUUID()+":"+uid);create(e);count++;}return Result.success(count);}
}