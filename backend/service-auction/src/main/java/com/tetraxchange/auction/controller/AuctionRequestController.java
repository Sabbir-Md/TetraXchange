package com.tetraxchange.auction.controller;

import com.tetraxchange.auction.config.BidderIdentity;
import com.tetraxchange.auction.mapper.AuctionMapper;
import com.tetraxchange.auction.mapper.AuctionRequestMapper;
import com.tetraxchange.auction.service.impl.AuctionServiceImpl;
import com.tetraxchange.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/auctions")
public class AuctionRequestController {
    private final AuctionRequestMapper requests;
    private final AuctionMapper auctions;
    private final BidderIdentity identity;
    private final ZoneId zone;
    private final AuctionServiceImpl lifecycle;
    public AuctionRequestController(AuctionRequestMapper requests,AuctionMapper auctions,BidderIdentity identity,AuctionServiceImpl lifecycle,
                                    @Value("${auction.zone}") String zone) {
        this.lifecycle=lifecycle; this.requests=requests; this.auctions=auctions; this.identity=identity; this.zone=ZoneId.of(zone);
    }
    private long role(JwtAuthenticationToken auth,String expected) {
        long id=identity.requireUserId(auth);
        if (!expected.equals(auth.getToken().getClaimAsString("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Role required");
        return id;
    }
    private static void check(boolean valid,String message) {
        if (!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,message);
    }
    private static void note(String value) { check(value==null || value.length()<=1000,"Note too long"); }
    public record Submission(long productId,BigDecimal startingPrice,String note) {}
    public record Decision(Instant startsAt,Integer capacity,String note) {}
    @PostMapping("/requests")
    @Transactional
    public Result<Map<String,Object>> submit(JwtAuthenticationToken auth,@RequestBody Submission body) {
        long seller=role(auth,"SELLER");
        check(body.productId()>0 && body.startingPrice()!=null && body.startingPrice().signum()>0 && body.startingPrice().scale()<=2 && body.startingPrice().compareTo(new BigDecimal("9999999999.99"))<=0,"Invalid product or price");
        note(body.note());
        check(requests.eligible(body.productId(),seller)!=null,"Product unavailable or not owned");
        check(requests.active(body.productId())==0,"Product already has an active auction request");
        requests.submit(body.productId(),seller,body.startingPrice(),body.note());
        return Result.success(Map.of("status","PENDING"));
    }
    @GetMapping("/requests/mine")
    public Result<?> mine(JwtAuthenticationToken auth) { return Result.success(requests.mine(role(auth,"SELLER"))); }
    @GetMapping("/requests/admin")
    public Result<?> all(JwtAuthenticationToken auth) { role(auth,"ADMIN"); return Result.success(requests.all()); }
    @GetMapping("/requests/admin/statistics")
    public Result<Map<String,Object>> requestStatistics(JwtAuthenticationToken auth) {
        role(auth,"ADMIN");
        return Result.success(Map.of("pendingRequests", requests.pendingCount()));
    }
    @PostMapping("/requests/{id}/withdraw")
    @Transactional
    public Result<?> withdraw(JwtAuthenticationToken auth,@PathVariable("id") long id) {
        check(requests.withdraw(id,role(auth,"SELLER"))==1,"No pending request to withdraw");
        return Result.success(Map.of("status","WITHDRAWN"));
    }
    @PostMapping("/requests/{id}/approve")
    @Transactional
    public Result<?> approve(JwtAuthenticationToken auth,@PathVariable("id") long id,@RequestBody Decision body) {
        long admin=role(auth,"ADMIN");
        note(body.note());
        check(body.startsAt()!=null && body.capacity()!=null && body.capacity()>=5 && body.capacity()<=10,"Future start and capacity 5-10 required");
        var start=LocalDateTime.ofInstant(body.startsAt(),ZoneOffset.UTC);
        check(start.isAfter(auctions.utcNow()),"Start must be in the future");
        check(requests.scheduleGuard()!=null,"Scheduling guard missing");
        check(requests.overlaps(start)==0,"Auction schedule overlaps another auction");
        var row=requests.lock(id);
        check(row!=null && "PENDING".equals(row.get("status")),"Request is not pending");
        long product=((Number)row.get("product_id")).longValue(),seller=((Number)row.get("seller_id")).longValue();
        check(requests.eligible(product,seller)!=null,"Product no longer available");
        Map<String,Object> schedule=new HashMap<>();
        schedule.put("day",body.startsAt().atZone(zone).toLocalDate());
        schedule.put("start",start); schedule.put("product",product); schedule.put("seller",seller);
        schedule.put("price",row.get("proposed_starting_price")); schedule.put("capacity",body.capacity());
        check(requests.reserve(product,seller)==1,"Product stock unavailable");
        requests.schedule(schedule);
        long auction=((Number)schedule.get("id")).longValue();
        check(requests.review(id,"APPROVED",admin,body.note(),auction)==1,"Review conflict");
        requests.announce(auction,start);
        requests.notifySeller(seller,id,"Approved. Auction #"+auction+" starts at "+start+" UTC.");
        return Result.success(Map.of("status","APPROVED","auctionId",auction));
    }
    @PostMapping("/requests/{id}/reject")
    @Transactional
    public Result<?> reject(JwtAuthenticationToken auth,@PathVariable("id") long id,@RequestBody Decision body) {
        long admin=role(auth,"ADMIN");
        note(body.note()); check(body.note()!=null && !body.note().isBlank(),"Rejection reason required");
        var row=requests.lock(id);
        check(row!=null && "PENDING".equals(row.get("status")),"Request is not pending");
        check(requests.review(id,"REJECTED",admin,body.note(),null)==1,"Request is not pending");
        requests.notifySeller(((Number)row.get("seller_id")).longValue(),id,"Rejected: "+body.note());
        return Result.success(Map.of("status","REJECTED"));
    }
    @PostMapping("/requests/auction/{id}/cancel")
    public Result<?> cancel(JwtAuthenticationToken auth,@PathVariable("id") long id,@RequestBody Decision body) {
        long admin=role(auth,"ADMIN"); note(body.note()); check(body.note()!=null && !body.note().isBlank(),"Cancellation reason required");
        lifecycle.cancel(id,admin,body.note());
        return Result.success(Map.of("status","CANCELLED"));
    }
    @GetMapping("/upcoming")
    public Result<?> upcoming() { return Result.success(requests.upcoming().stream().map(AuctionServiceImpl::view).toList()); }
}
