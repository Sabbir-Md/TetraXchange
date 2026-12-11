package com.tetraxchange.auction.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Component
public class RedisAdmission {

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> script;

    public RedisAdmission(StringRedisTemplate redis) {
        this.redis = redis;
        this.script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("redis/join-auction.lua"));
        script.setResultType(Long.class);
    }

    public boolean accept(
            long auctionId, long userId, int capacity, List<Long> committedUsers) {

        String[] args = new String[committedUsers.size() + 2];
        args[0] = Long.toString(userId);
        args[1] = Integer.toString(capacity);

        for (int i = 0; i < committedUsers.size(); i++) {
            args[i + 2] = committedUsers.get(i).toString();
        }

        try {
            Long result = redis.execute(
                    script,
                    List.of("auction:" + auctionId + ":participants"),
                    (Object[]) args
            );

            if (result != null && (result == 0L || result == 1L || result == 2L)) {
                return result == 1L || result == 2L;
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Admission unavailable");
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Admission unavailable", ex);
        }
    }
}