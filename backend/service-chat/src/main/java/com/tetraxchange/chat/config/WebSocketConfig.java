package com.tetraxchange.chat.config;
import com.tetraxchange.chat.service.AuthenticatedUserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.socket.config.annotation.*;
import java.security.Principal;
import java.time.Instant;
import java.util.Set;

@Configuration @EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
 public record ChatPrincipal(Long userId,Instant expiresAt) implements Principal {
  public String getName(){return userId.toString();}
 }
 private final JwtDecoder decoder;
 private final AuthenticatedUserService users;
 @Value("${chat.web-origin}") private String origin;
 public WebSocketConfig(JwtDecoder decoder,AuthenticatedUserService users){this.decoder=decoder;this.users=users;}
 @Override public void registerStompEndpoints(StompEndpointRegistry registry){registry.addEndpoint("/ws/chat").setAllowedOrigins(origin);}
 @Override public void configureMessageBroker(MessageBrokerRegistry registry){registry.enableSimpleBroker("/queue");registry.setApplicationDestinationPrefixes("/app");registry.setUserDestinationPrefix("/user");}
 @Override public void configureWebSocketTransport(WebSocketTransportRegistration registration){registration.setMessageSizeLimit(16384).setSendBufferSizeLimit(65536).setSendTimeLimit(10000);}
 @Override public void configureClientInboundChannel(ChannelRegistration registration){
  registration.interceptors(new ChannelInterceptor(){
   @Override public Message<?> preSend(Message<?> message,MessageChannel channel){
    StompHeaderAccessor a=MessageHeaderAccessor.getAccessor(message,StompHeaderAccessor.class);
    if(a==null)throw new MessagingException("Invalid frame");
    StompCommand cmd=a.getCommand();
    if(cmd==StompCommand.CONNECT||cmd==StompCommand.STOMP){
     String header=a.getFirstNativeHeader("Authorization");
     if(header==null||!header.startsWith("Bearer "))throw new MessagingException("Authentication required");
     Jwt jwt=decoder.decode(header.substring(7));
     if(!Set.of("BUYER","SELLER").contains(jwt.getClaimAsString("role"))||!jwt.getExpiresAt().isAfter(Instant.now()))throw new MessagingException("Access denied");
     a.setUser(new ChatPrincipal(users.resolveUserId(jwt),jwt.getExpiresAt()));
     a.removeNativeHeader("Authorization");return message;
    }
    if(cmd==StompCommand.DISCONNECT||cmd==StompCommand.UNSUBSCRIBE||cmd==null)return message;
    if(!(a.getUser() instanceof ChatPrincipal p)||!p.expiresAt().isAfter(Instant.now()))throw new MessagingException("Authentication required");
    String dest=a.getDestination();
    if(cmd==StompCommand.SEND&&"/app/chat/send".equals(dest))return message;
    if(cmd==StompCommand.SUBSCRIBE&&dest!=null&&Set.of("/user/queue/chat/messages","/user/queue/chat/ack","/user/queue/chat/read","/user/queue/chat/errors").contains(dest))return message;
    throw new MessagingException("Destination not allowed");
   }
  });
 }
 @Override public void configureClientOutboundChannel(ChannelRegistration registration){
  registration.interceptors(new ChannelInterceptor(){
   @Override public Message<?> preSend(Message<?> message,MessageChannel channel){
    var a=MessageHeaderAccessor.getAccessor(message,org.springframework.messaging.simp.SimpMessageHeaderAccessor.class);
    if(a!=null&&a.getUser() instanceof ChatPrincipal p&&!p.expiresAt().isAfter(Instant.now()))return null;
    return message;
   }
  });
 }
}
