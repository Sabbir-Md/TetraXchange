
package com.tetraxchange.admin.config;

import feign.RequestInterceptor;
import feign.Retryer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor authenticationInterceptor() {

        return template -> {

            var authentication =
                    SecurityContextHolder.getContext()
                            .getAuthentication();

            if (authentication instanceof JwtAuthenticationToken jwt
                    && authentication.isAuthenticated()) {

                template.header(
                        "Authorization",
                        "Bearer " + jwt.getToken().getTokenValue()
                );
            }
        };
    }

    @Bean
    public Retryer feignRetryer() {
        return Retryer.NEVER_RETRY;
    }
}