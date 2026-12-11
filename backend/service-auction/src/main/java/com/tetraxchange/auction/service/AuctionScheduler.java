package com.tetraxchange.auction.service;

import com.tetraxchange.auction.client.ProductClient;
import com.tetraxchange.auction.entity.Auction;
import com.tetraxchange.auction.mapper.AuctionMapper;
import com.tetraxchange.auction.service.impl.AuctionServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class AuctionScheduler {

    private static final Logger log = LoggerFactory.getLogger(AuctionScheduler.class);

    private final AuctionMapper auctions;
    private final AuctionServiceImpl service;
    private final ProductClient products;
    private final ZoneId zone;
    private final int capacity;

    public AuctionScheduler(
            AuctionMapper auctions,
            AuctionServiceImpl service,
            ProductClient products,
            @Value("${auction.zone}") String zone,
            @Value("${auction.capacity}") int capacity) {

        if (capacity < 5 || capacity > 10) {
            throw new IllegalArgumentException("auction.capacity must be between 5 and 10");
        }

        this.auctions = auctions;
        this.service = service;
        this.products = products;
        this.zone = ZoneId.of(zone);
        this.capacity = capacity;
    }

    @Scheduled(fixedDelayString = "${auction.tick-ms}")
    public void tick() {
        LocalDateTime now = auctions.utcNow();
        LocalDate today = now.atOffset(ZoneOffset.UTC).atZoneSameInstant(zone).toLocalDate();

        for (Long id : auctions.dueTransitions(today)) {
            try {
                service.transition(id);
            } catch (RuntimeException ex) {
                log.warn("Auction {} transition will retry", id, ex);
            }
        }

        planIfMissing(today.plusDays(1));
        Auction auction = planIfMissing(today);

        if ("SCHEDULED".equals(auction.getStatus()) && !now.isBefore(auction.getStartsAt())) {
            try {
                products.sample().ifPresent(product ->
                        service.open(auction.getId(), product.id(), product.sellerId(), product.price()));
            } catch (RuntimeException ex) {
                log.warn("Product selection for auction {} will retry", auction.getId(), ex);
            }
        }
    }

    private Auction planIfMissing(LocalDate day) {
        Auction existing = auctions.findByDay(day);
        if (existing != null) {
            return existing;
        }

        Instant midnight = day.atStartOfDay(zone).toInstant();
        Instant nextMidnight = day.plusDays(1).atStartOfDay(zone).toInstant();
        long start = ThreadLocalRandom.current()
                .nextLong(midnight.getEpochSecond(), nextMidnight.getEpochSecond());

        auctions.plan(day, LocalDateTime.ofEpochSecond(start, 0, ZoneOffset.UTC), capacity);
        return auctions.findByDay(day);
    }
}