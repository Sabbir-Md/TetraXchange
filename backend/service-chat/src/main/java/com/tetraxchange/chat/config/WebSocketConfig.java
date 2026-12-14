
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

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig
        implements WebSocketMessageBrokerConfigurer {

 // ==========================================
 // AUTHENTICATED CHAT PRINCIPAL
 // ==========================================

 public record ChatPrincipal(
         Long userId,
         Instant expiresAt
 ) implements Principal {

  @Override
  public String getName() {
   return userId.toString();
  }
 }

 private final JwtDecoder decoder;

 private final AuthenticatedUserService users;

 @Value("${chat.web-origin}")
 private String origin;

 // ==========================================
 // ALLOWED SUBSCRIPTIONS
 // ==========================================

 private static final Set<String>
         ALLOWED_SUBSCRIPTIONS = Set.of(

         "/user/queue/chat/messages",
         "/user/queue/chat/ack",
         "/user/queue/chat/read",
         "/user/queue/chat/errors",
         "/user/queue/chat/changes"

 );

 public WebSocketConfig(
         JwtDecoder decoder,
         AuthenticatedUserService users
 ) {

  this.decoder = decoder;
  this.users = users;
 }

 // ==========================================
 // WEBSOCKET ENDPOINT
 // ==========================================

 @Override
 public void registerStompEndpoints(
         StompEndpointRegistry registry
 ) {

  registry.addEndpoint("/ws/chat")
          .setAllowedOrigins(origin.split("\\s*,\\s*"));
 }

 // ==========================================
 // MESSAGE BROKER
 // ==========================================

 @Override
 public void configureMessageBroker(
         MessageBrokerRegistry registry
 ) {

  registry.enableSimpleBroker("/queue");

  registry.setApplicationDestinationPrefixes(
          "/app"
  );

  registry.setUserDestinationPrefix(
          "/user"
  );
 }

 // ==========================================
 // TRANSPORT CONFIGURATION
 // ==========================================

 @Override
 public void configureWebSocketTransport(
         WebSocketTransportRegistration registration
 ) {

  registration
          .setMessageSizeLimit(16384)
          .setSendBufferSizeLimit(65536)
          .setSendTimeLimit(10000);
 }

 // ==========================================
 // INBOUND AUTHENTICATION
 // ==========================================

 @Override
 public void configureClientInboundChannel(
         ChannelRegistration registration
 ) {

  registration.interceptors(

          new ChannelInterceptor() {

           @Override
           public Message<?> preSend(
                   Message<?> message,
                   MessageChannel channel
           ) {

            StompHeaderAccessor accessor =
                    MessageHeaderAccessor.getAccessor(
                            message,
                            StompHeaderAccessor.class
                    );

            if (accessor == null) {

             throw new MessagingException(
                     "Invalid frame"
             );
            }

            StompCommand command =
                    accessor.getCommand();

            // Authenticate connection

            if (
                    command == StompCommand.CONNECT ||
                            command == StompCommand.STOMP
            ) {

             String header =
                     accessor.getFirstNativeHeader(
                             "Authorization"
                     );

             if (
                     header == null ||
                             !header.startsWith("Bearer ")
             ) {

              throw new MessagingException(
                      "Authentication required"
              );
             }

             Jwt jwt = decoder.decode(
                     header.substring(7)
             );

             String role =
                     jwt.getClaimAsString("role");

             if (
                     role == null ||
                             !Set.of("BUYER", "SELLER")
                                     .contains(role) ||
                             jwt.getExpiresAt() == null ||
                             !jwt.getExpiresAt()
                                     .isAfter(Instant.now())
             ) {

              throw new MessagingException(
                      "Access denied"
              );
             }

             accessor.setUser(
                     new ChatPrincipal(
                             users.resolveUserId(jwt),
                             jwt.getExpiresAt()
                     )
             );

             accessor.removeNativeHeader(
                     "Authorization"
             );

             return message;
            }

            // Allow connection cleanup

            if (
                    command == StompCommand.DISCONNECT ||
                            command == StompCommand.UNSUBSCRIBE ||
                            command == null
            ) {

             return message;
            }

            // Validate active session

            if (
                    !(accessor.getUser()
                            instanceof ChatPrincipal principal) ||
                            !principal.expiresAt()
                                    .isAfter(Instant.now())
            ) {

             throw new MessagingException(
                     "Authentication required"
             );
            }

            String destination =
                    accessor.getDestination();

            // Allow sending chat messages

            if (
                    command == StompCommand.SEND &&
                            "/app/chat/send".equals(destination)
            ) {

             return message;
            }

            // Allow private subscriptions

            if (
                    command == StompCommand.SUBSCRIBE &&
                            destination != null &&
                            ALLOWED_SUBSCRIPTIONS
                                    .contains(destination)
            ) {

             return message;
            }

            throw new MessagingException(
                    "Destination not allowed"
            );
           }
          }
  );
 }

 // ==========================================
 // OUTBOUND SESSION VALIDATION
 // ==========================================

 @Override
 public void configureClientOutboundChannel(
         ChannelRegistration registration
 ) {

  registration.interceptors(

          new ChannelInterceptor() {

           @Override
           public Message<?> preSend(
                   Message<?> message,
                   MessageChannel channel
           ) {

            var accessor =
                    MessageHeaderAccessor.getAccessor(
                            message,
                            org.springframework.messaging.simp
                                    .SimpMessageHeaderAccessor.class
                    );

            if (
                    accessor != null &&
                            accessor.getUser()
                                    instanceof ChatPrincipal principal &&
                            !principal.expiresAt()
                                    .isAfter(Instant.now())
            ) {

             return null;
            }

            return message;
           }
          }
  );
 }
}