
package com.tetraxchange.auction.controller;

import com.tetraxchange.auction.entity.Auction;
import com.tetraxchange.auction.mapper.AuctionMapper;
import com.tetraxchange.common.Result;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Locale;

@RestController
@RequestMapping("/auctions/admin")
public class AdminAuctionController {

    private final AuctionMapper mapper;
    private final JwtDecoder jwtDecoder;

    public AdminAuctionController(
            AuctionMapper mapper,
            JwtDecoder jwtDecoder
    ) {
        this.mapper = mapper;
        this.jwtDecoder = jwtDecoder;
    }

    public record AuctionPage(
            List<Auction> items,
            int page,
            int size,
            long totalElements
    ) {}

    @GetMapping
    public Result<AuctionPage> findAll(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization,

            @RequestParam(required = false) String status,

            @RequestParam(defaultValue = "1") int page,

            @RequestParam(defaultValue = "20") int size
    ) {

        requireAdmin(authorization);

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination"
            );
        }

        if (status != null) {

            status = status.strip()
                    .toUpperCase(Locale.ROOT);

            if (status.isEmpty()) {
                status = null;
            } else if (status.length() > 40) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid status"
                );
            }
        }

        long offset = (long) (page - 1) * size;

        return Result.success(
                new AuctionPage(
                        mapper.findAdminAuctions(
                                status, size, offset
                        ),
                        page,
                        size,
                        mapper.countAdminAuctions(status)
                )
        );
    }

    @GetMapping("/{id}")
    public Result<Auction> findById(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization,

            @PathVariable long id
    ) {

        requireAdmin(authorization);

        Auction auction = mapper.findById(id);

        if (auction == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Auction not found"
            );
        }

        return Result.success(auction);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization
    ) {

        requireAdmin(authorization);

        return Result.success(
                Map.of(
                        "totalAuctions",
                        mapper.countAdminAuctions(null),

                        "byStatus",
                        mapper.adminStatistics()
                )
        );
    }

    private void requireAdmin(String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")
                || authorization.substring(7).isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        Jwt jwt;

        try {

            jwt = jwtDecoder.decode(
                    authorization.substring(7)
            );

        } catch (JwtException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token"
            );
        }

        if (!"ADMIN".equals(
                jwt.getClaimAsString("role")
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator access required"
            );
        }
    }
}