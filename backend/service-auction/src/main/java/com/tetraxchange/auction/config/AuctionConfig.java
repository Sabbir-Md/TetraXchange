package com.tetraxchange.auction.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
@Configuration
@EnableWebSocketMessageBroker
public class AuctionConfig implements WebSocketMessageBrokerConfigurer {

    private static final Pattern PUBLIC_TOPIC =
            Pattern.compile("/topic/auctions/[1-9][0-9]*");
    private static final Pattern BID_DESTINATION =
            Pattern.compile("/app/auctions/[1-9][0-9]*/bid");

    private final JwtDecoder decoder;
    private final BidderIdentity identity;
    private final String webOrigin;

    public AuctionConfig(
            JwtDecoder decoder,
            BidderIdentity identity,
            @Value("${auction.web-origin}") String webOrigin) {

        this.decoder = decoder;
        this.identity = identity;
        this.webOrigin = webOrigin;
    }

    @Bean
    public SecurityFilterChain auctionSecurity(HttpSecurity http)
            throws Exception {

        JwtGrantedAuthoritiesConverter authorities =
                new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authorities);

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))
                .authorizeHttpRequests(requests -> requests

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/actuator/health"
                        ).permitAll()

                        .requestMatchers(
                                "/auctions/admin",
                                "/auctions/admin/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/auctions/requests/**",
                                "/auctions/requests"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/ws/auctions",
                                "/auctions/today",
                                "/auctions/history",
                                "/auctions/*"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/auctions/*/participation",
                                "/auctions/me/history",
                                "/auctions/me/statistics",
                                "/auctions/*/me/bids"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/auctions/*/join"
                        ).authenticated()

                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(server ->
                        server.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(converter)
                        )
                );

        return http.build();
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/auctions").setAllowedOrigins(webOrigin.split("\\s*,\\s*"));
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor headers =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (headers == null) {
                    throw new AccessDeniedException("STOMP headers required");
                }

                StompCommand command = headers.getCommand();
                if (command == null
                        || command == StompCommand.DISCONNECT
                        || command == StompCommand.UNSUBSCRIBE) {
                    return message;
                }

                switch (command) {
                    case CONNECT, STOMP -> authenticate(headers);
                    case SUBSCRIBE -> checkSubscription(headers);
                    case SEND -> checkBidDestination(headers);
                    default -> throw new AccessDeniedException("STOMP command denied");
                }

                return message;
            }
        });
    }

    private void authenticate(StompHeaderAccessor headers) {
        String bearer = headers.getFirstNativeHeader("Authorization");
        if (bearer == null) {
            return; // A spectator can connect anonymously.
        }
        if (!bearer.startsWith("Bearer ")) {
            throw new AccessDeniedException("Invalid bearer token");
        }

        var jwt = decoder.decode(bearer.substring(7));
        var authentication = new JwtAuthenticationToken(jwt, List.of());
        identity.requireUserId(authentication);
        headers.setUser(authentication);
    }

    private void checkSubscription(StompHeaderAccessor headers) {
        String destination = headers.getDestination();
        if (destination != null && PUBLIC_TOPIC.matcher(destination).matches()) {
            return;
        }

        if ("/user/queue/auction-ack".equals(destination)
                || "/user/queue/auction-errors".equals(destination)) {
            identity.requireUserId(headers.getUser());
            return;
        }

        throw new AccessDeniedException("Subscription denied");
    }

    private void checkBidDestination(StompHeaderAccessor headers) {
        String destination = headers.getDestination();
        if (destination == null || !BID_DESTINATION.matcher(destination).matches()) {
            throw new AccessDeniedException("Destination denied");
        }

        identity.requireUserId(headers.getUser());
    }
}