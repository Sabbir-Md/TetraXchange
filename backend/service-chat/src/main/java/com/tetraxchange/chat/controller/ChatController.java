package com.tetraxchange.chat.controller;
import com.tetraxchange.chat.dto.request.*;
import com.tetraxchange.chat.dto.response.*;
import com.tetraxchange.chat.service.*;
import com.tetraxchange.common.Result;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/chat")
public class ChatController {
 @Resource private IChatService chat;
 @Resource private AuthenticatedUserService users;
 @Resource private SimpMessagingTemplate broker;
 @PostMapping("/conversations") public Result<ConversationResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody CreateConversationRequest request){return Result.success(chat.create(users.resolveUserId(jwt),request));}
 @GetMapping("/conversations") public Result<List<ConversationResponse>> list(@AuthenticationPrincipal Jwt jwt){return Result.success(chat.list(users.resolveUserId(jwt)));}
 @GetMapping("/conversations/{id}") public Result<ConversationResponse> detail(@AuthenticationPrincipal Jwt jwt,@PathVariable("id") Long id){return Result.success(chat.detail(users.resolveUserId(jwt),id));}
 @GetMapping("/conversations/{id}/messages") public Result<List<MessageResponse>> history(@AuthenticationPrincipal Jwt jwt,@PathVariable("id") Long id,@RequestParam(value="before",required=false) Long before,@RequestParam(value="size",defaultValue="50") int size){return Result.success(chat.history(users.resolveUserId(jwt),id,before,size));}
 @PutMapping("/conversations/{id}/read") public Result<ReadReceiptResponse> read(@AuthenticationPrincipal Jwt jwt,@PathVariable("id") Long id){
  Long user=users.resolveUserId(jwt);ConversationResponse c=chat.detail(user,id);ReadReceiptResponse r=chat.read(user,id);
  broker.convertAndSendToUser(c.getOtherUserId().toString(),"/queue/chat/read",r);broker.convertAndSendToUser(user.toString(),"/queue/chat/read",r);return Result.success(r);
 }
 @GetMapping("/unread-count") public Result<Long> unread(@AuthenticationPrincipal Jwt jwt){return Result.success(chat.unread(users.resolveUserId(jwt)));}
}
