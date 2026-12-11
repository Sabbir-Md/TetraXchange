package com.tetraxchange.chat.controller;
import com.tetraxchange.chat.config.WebSocketConfig.ChatPrincipal;
import com.tetraxchange.chat.dto.request.SendMessageRequest;
import com.tetraxchange.chat.dto.response.*;
import com.tetraxchange.chat.service.IChatService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.time.Instant;
import java.util.Map;
@Controller
public class ChatMessageController {
 @Resource private IChatService chat;
 @Resource private SimpMessagingTemplate broker;
 @MessageMapping("/chat/send")
 @SendToUser(value="/queue/chat/ack",broadcast=false)
 public MessageResponse send(@Valid @Payload SendMessageRequest request,Principal principal){
  if(!(principal instanceof ChatPrincipal p)||!p.expiresAt().isAfter(Instant.now()))throw new IllegalArgumentException("Authentication required");
  ConversationResponse c=chat.detail(p.userId(),request.getConversationId());
  MessageResponse m=chat.send(p.userId(),request);
  broker.convertAndSendToUser(c.getOtherUserId().toString(),"/queue/chat/messages",m);
  broker.convertAndSendToUser(p.getName(),"/queue/chat/messages",m);
  return m;
 }
 @MessageExceptionHandler
 @SendToUser(value="/queue/chat/errors",broadcast=false)
 public Map<String,Object> error(Exception e){
  if(e instanceof ResponseStatusException r)return Map.of("status",r.getStatusCode().value(),"message",r.getReason()==null?"Request failed":r.getReason());
  return Map.of("status",400,"message","Message could not be processed");
 }
}
