package com.tetraxchange.auction.service;

import com.tetraxchange.auction.mapper.AuctionMapper;
import com.tetraxchange.auction.mapper.AuctionRequestMapper;
import com.tetraxchange.auction.service.impl.AuctionServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.ZoneId;
import java.time.ZoneOffset;

@Component
public class AuctionScheduler {
    private static final Logger log = LoggerFactory.getLogger(AuctionScheduler.class);
    private final AuctionMapper auctions;
    private final AuctionRequestMapper requests;
    private final AuctionServiceImpl service;
    private final ZoneId zone;
    public AuctionScheduler(AuctionMapper auctions, AuctionRequestMapper requests,
            AuctionServiceImpl service, @Value("${auction.zone}") String zone) {
        this.auctions = auctions;
        this.requests = requests;
        this.service = service;
        this.zone = ZoneId.of(zone);
    }
    @Scheduled(fixedDelayString = "${auction.tick-ms}")
    public void tick() {
        var today = auctions.utcNow().atOffset(ZoneOffset.UTC).atZoneSameInstant(zone).toLocalDate();
        for (Long id : auctions.dueTransitions(today)) {
            try { service.transition(id); }
            catch (RuntimeException ex) { log.warn("Auction transition failed: {}", id, ex); }
        }
        for (Long id : requests.dueApproved()) {
            try {
                var a = auctions.findById(id);
                if (a != null) service.open(id, a.getProductId(), a.getSellerId(), a.getStartingPrice());
            } catch (RuntimeException ex) { log.warn("Scheduled auction opening failed: {}", id, ex); }
        }
    }
}
