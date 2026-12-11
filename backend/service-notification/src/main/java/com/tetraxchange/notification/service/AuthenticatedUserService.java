
package com.tetraxchange.notification.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.notification.client.UserClient;
import com.tetraxchange.common.Result;

import feign.FeignException;
import jakarta.annotation.Resource;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthenticatedUserService {

    @Resource
    private UserClient userClient;


    // ========================================
    // RESOLVE AUTHENTICATED USER PROFILE
    // ========================================

    public Long resolveUserId(Jwt jwt) {

        if (jwt == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        Result<JsonNode> response;

        try {

            response = userClient.getMyProfile(
                    "Bearer " + jwt.getTokenValue()
            );

        } catch (FeignException exception) {

            if (exception.status() == 401) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication failed"
                );
            }

            if (exception.status() == 403) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Access denied"
                );
            }

            if (exception.status() == 404) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Please complete your user profile"
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User service is temporarily unavailable"
            );
        }

        if (response == null
                || response.getCode() != 200
                || response.getData() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response from user service"
            );
        }

        JsonNode profile = response.getData();

        JsonNode idNode = profile.get("id");

        JsonNode identityIdNode = profile.get("identityId");

        if (idNode == null
                || !idNode.isIntegralNumber()
                || !idNode.canConvertToLong()
                || idNode.asLong() <= 0
                || identityIdNode == null
                || !identityIdNode.isIntegralNumber()
                || !identityIdNode.canConvertToLong()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid user profile"
            );
        }

        long identityId = Long.parseLong(jwt.getSubject());

        if (identityIdNode.asLong() != identityId) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User identity verification failed"
            );
        }

        return idNode.asLong();
    }


    // ========================================
    // VERIFY REQUEST OWNERSHIP
    // ========================================

    public Long verifyUserId(
            Jwt jwt,
            Long requestedUserId
    ) {

        Long authenticatedUserId = resolveUserId(jwt);

        if (requestedUserId != null
                && !authenticatedUserId.equals(requestedUserId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access to another user's notifications is forbidden"
            );
        }

        return authenticatedUserId;
    }
}

