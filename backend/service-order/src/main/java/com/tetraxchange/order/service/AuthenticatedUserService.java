
package com.tetraxchange.order.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.order.client.UserClient;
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

    public String resolveDeliveryAddress(Jwt jwt, Long addressId) {
        if (jwt == null || addressId == null || addressId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Delivery address is required");
        }
        Result<JsonNode> result;
        try {
            result = userClient.getAddress(addressId, "Bearer " + jwt.getTokenValue());
        } catch (FeignException e) {
            if (e.status() == 404 || e.status() == 403) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected delivery address is unavailable");
            }
            if (e.status() == 401) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User Service unavailable");
        }
        if (result == null || result.getCode() != 200 || result.getData() == null
                || result.getData().path("id").asLong(-1) != addressId) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid delivery address response");
        }
        JsonNode address = result.getData();
        java.util.List<String> parts = new java.util.ArrayList<>();
        for (String field : java.util.List.of("recipientName", "phoneNumber", "streetAddress",
                "district", "city", "province", "postalCode", "country")) {
            String value = address.path(field).asText("").strip();
            if (value.isEmpty() && java.util.List.of("recipientName", "phoneNumber", "streetAddress", "city", "country").contains(field)) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Incomplete delivery address");
            }
            if (!value.isEmpty()) parts.add(value);
        }
        return String.join(", ", parts);
    }

    public Long verifyUserId(
            Jwt jwt,
            Long requestedUserId
    ) {

        Long authenticatedUserId = resolveUserId(jwt);

        if (requestedUserId != null
                && !authenticatedUserId.equals(requestedUserId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access to another user's AI records is forbidden"
            );
        }

        return authenticatedUserId;
    }
}

