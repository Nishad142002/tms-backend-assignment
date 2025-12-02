package com.nishadsheikh.tms.controller;

import com.nishadsheikh.tms.dto.BidRequest;
import com.nishadsheikh.tms.entity.Bid;
import com.nishadsheikh.tms.enums.BidStatus;
import com.nishadsheikh.tms.service.BidService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/bid")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    // 1. POST /bid
    @PostMapping
    public ResponseEntity<Bid> placeBid(@Valid @RequestBody BidRequest request) {
        return new ResponseEntity<>(bidService.placeBid(request), HttpStatus.CREATED);
    }

    // 2. GET /bid?loadId=...&transporterId=...&status=...
    @GetMapping
    public ResponseEntity<List<Bid>> getBids(
            @RequestParam(required = false) UUID loadId,
            @RequestParam(required = false) UUID transporterId,
            @RequestParam(required = false) BidStatus status) {
        return ResponseEntity.ok(bidService.getBids(loadId, transporterId, status));
    }

    // 3. GET /bid/{bidId}
    @GetMapping("/{bidId}")
    public ResponseEntity<Bid> getBid(@PathVariable UUID bidId) {
        return ResponseEntity.ok(bidService.getBidById(bidId));
    }

    // 4. PATCH /bid/{bidId}/reject
    @PatchMapping("/{bidId}/reject")
    public ResponseEntity<Void> rejectBid(@PathVariable UUID bidId) {
        bidService.rejectBid(bidId);
        return ResponseEntity.noContent().build();
    }
}
