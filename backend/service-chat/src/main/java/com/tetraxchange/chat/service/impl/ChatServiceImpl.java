package com.tetraxchange.chat.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.chat.client.ProductClient;
import com.tetraxchange.chat.dto.request.*;
import com.tetraxchange.chat.dto.response.*;
import com.tetraxchange.chat.entity.*;
import com.tetraxchange.chat.mapper.*;
import com.tetraxchange.chat.service.IChatService;
import com.tetraxchange.common.Result;
import feign.FeignException;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ChatServiceImpl implements IChatService {
 @Resource private ConversationMapper conversations;
 @Resource private ChatMessageMapper messages;
 @Resource private ProductClient products;
 private ResponseStatusException error(HttpStatus status,String message){return new ResponseStatusException(status,message);}
 private Conversation member(Long user,Long id,boolean lock){
  Conversation c=lock?conversations.lock(id):conversations.selectById(id);
  if(c==null || !(user.equals(c.getBuyerId())||user.equals(c.getSellerId()))) throw error(HttpStatus.NOT_FOUND,"Conversation not found");
  return c;
 }
 private LambdaQueryWrapper<Conversation> owned(Long user){
  return new LambdaQueryWrapper<Conversation>().and(q->q.eq(Conversation::getBuyerId,user).or().eq(Conversation::getSellerId,user));
 }
 private LambdaQueryWrapper<ChatMessage> in(Long id){return new LambdaQueryWrapper<ChatMessage>().eq(ChatMessage::getConversationId,id);}
 private MessageResponse message(ChatMessage m){MessageResponse r=new MessageResponse();BeanUtils.copyProperties(m,r);return r;}
 private ConversationResponse response(Conversation c,Long user){
  ConversationResponse r=new ConversationResponse();BeanUtils.copyProperties(c,r);
  r.setOtherUserId(user.equals(c.getBuyerId())?c.getSellerId():c.getBuyerId());
  ChatMessage last=messages.selectOne(in(c.getId()).orderByDesc(ChatMessage::getId).last("LIMIT 1"));
  if(last!=null){r.setLastMessage(last.getContent());r.setLastSenderId(last.getSenderId());r.setLastMessageAt(last.getCreatedAt());}
  r.setUnreadCount(messages.selectCount(in(c.getId()).ne(ChatMessage::getSenderId,user).eq(ChatMessage::getIsRead,false)));
  return r;
 }
 @Override @Transactional public ConversationResponse create(Long user,CreateConversationRequest request){
  Result<JsonNode> result;
  try{result=products.getProductById(request.getProductId());}
  catch(FeignException e){throw error(e.status()==404?HttpStatus.NOT_FOUND:HttpStatus.SERVICE_UNAVAILABLE,"Product unavailable");}
  if(result==null||result.getCode()!=200||result.getData()==null)throw error(HttpStatus.BAD_GATEWAY,"Invalid product response");
  JsonNode seller=result.getData().path("sellerId");
  if(!seller.isIntegralNumber()||!seller.canConvertToLong()||seller.asLong()<=0)throw error(HttpStatus.BAD_GATEWAY,"Invalid seller");
  if(user.equals(seller.asLong()))throw error(HttpStatus.BAD_REQUEST,"Cannot chat with yourself");
  conversations.ensure(request.getProductId(),user,seller.asLong());
  Conversation c=conversations.selectOne(new LambdaQueryWrapper<Conversation>().eq(Conversation::getProductId,request.getProductId()).eq(Conversation::getBuyerId,user).eq(Conversation::getSellerId,seller.asLong()));
  return response(c,user);
 }
 @Override public List<ConversationResponse> list(Long user){return conversations.selectList(owned(user).orderByDesc(Conversation::getUpdatedAt,Conversation::getId).last("LIMIT 100")).stream().map(c->response(c,user)).toList();}
 @Override public ConversationResponse detail(Long user,Long id){return response(member(user,id,false),user);}
 @Override public List<MessageResponse> history(Long user,Long id,Long before,int size){
  member(user,id,false);
  if(size<1||size>100||before!=null&&before<=0)throw error(HttpStatus.BAD_REQUEST,"Invalid pagination");
  List<MessageResponse> result=new ArrayList<>(messages.selectList(in(id).lt(before!=null,ChatMessage::getId,before).orderByDesc(ChatMessage::getId).last("LIMIT "+size)).stream().map(this::message).toList());
  Collections.reverse(result);return result;
 }
 @Override @Transactional public MessageResponse send(Long user,SendMessageRequest request){
  member(user,request.getConversationId(),true);
  String content=request.getContent().strip();
  if(content.isBlank()||content.length()>2000)throw error(HttpStatus.BAD_REQUEST,"Invalid message");
  String key=request.getRequestId().toString();
  ChatMessage old=messages.selectOne(new LambdaQueryWrapper<ChatMessage>().eq(ChatMessage::getSenderId,user).eq(ChatMessage::getRequestId,key));
  if(old!=null){
   if(!old.getConversationId().equals(request.getConversationId())||!old.getContent().equals(content))throw error(HttpStatus.CONFLICT,"Request ID already used");
   return message(old);
  }
  ChatMessage m=new ChatMessage();m.setConversationId(request.getConversationId());m.setSenderId(user);m.setRequestId(key);m.setContent(content);m.setIsRead(false);m.setCreatedAt(LocalDateTime.now());
  messages.insert(m);conversations.touch(m.getConversationId());return message(m);
 }
 @Override @Transactional public ReadReceiptResponse read(Long user,Long id){
  member(user,id,true);
  ChatMessage last=messages.selectOne(in(id).ne(ChatMessage::getSenderId,user).orderByDesc(ChatMessage::getId).last("LIMIT 1"));
  LocalDateTime at=LocalDateTime.now();long lastId=last==null?0:last.getId();
  int count=messages.markRead(id,user,lastId,at);
  ReadReceiptResponse r=new ReadReceiptResponse();r.setConversationId(id);r.setReaderId(user);r.setLastReadMessageId(lastId);r.setUpdatedCount(count);r.setReadAt(at);return r;
 }
 @Override public long unread(Long user){
  List<Long> ids=conversations.selectList(owned(user).select(Conversation::getId)).stream().map(Conversation::getId).toList();
  return ids.isEmpty()?0:messages.selectCount(new LambdaQueryWrapper<ChatMessage>().in(ChatMessage::getConversationId,ids).ne(ChatMessage::getSenderId,user).eq(ChatMessage::getIsRead,false));
 }
}
