package com.tetraxchange.auction.config;

import com.tetraxchange.auction.service.AuthenticatedUserService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.Instant;
import java.util.List;

@Component
public class BidderIdentity {

    private final String audience;

    private final AuthenticatedUserService authenticatedUserService;

    public BidderIdentity(
            @Value("${jwt.audience}") String audience,
            AuthenticatedUserService authenticatedUserService
    ) {

        this.audience = audience;
        this.authenticatedUserService =
                authenticatedUserService;
    }

    public long requireUserId(Principal principal) {

        if (!(principal instanceof
                JwtAuthenticationToken authentication)
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "A bearer token is required"
            );
        }

        var jwt = authentication.getToken();

        List<String> audiences = jwt.getAudience();

        if (jwt.getExpiresAt() == null
                || !Instant.now().isBefore(jwt.getExpiresAt())
                || audiences == null
                || !audiences.contains(audience)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid auction access token"
            );
        }

        return authenticatedUserService.resolveUserId(jwt);
    }
}