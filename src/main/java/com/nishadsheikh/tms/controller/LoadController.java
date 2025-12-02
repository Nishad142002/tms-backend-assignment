package com.nishadsheikh.tms.controller;

import com.nishadsheikh.tms.dto.LoadRequest;
import com.nishadsheikh.tms.entity.Bid;
import com.nishadsheikh.tms.entity.Load;
import com.nishadsheikh.tms.enums.LoadStatus;
import com.nishadsheikh.tms.service.BidService;
import com.nishadsheikh.tms.service.LoadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/load")
@RequiredArgsConstructor
public class LoadController {

    private final LoadService loadService;
    private final BidService bidService;

    @PostMapping
    public ResponseEntity<Load> createLoad(@Valid @RequestBody LoadRequest request) {
        return new ResponseEntity<>(loadService.createLoad(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<Load>> getLoads(
            @RequestParam(required = false) String shipperId,
            @RequestParam(required = false) LoadStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(loadService.getLoads(shipperId, status, PageRequest.of(page, size)));
    }

    @GetMapping("/{loadId}")
    public ResponseEntity<Load> getLoadById(@PathVariable UUID loadId) {
        return ResponseEntity.ok(loadService.getLoadById(loadId));
    }

    @PatchMapping("/{loadId}/cancel")
    public ResponseEntity<Void> cancelLoad(@PathVariable UUID loadId) {
        loadService.cancelLoad(loadId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{loadId}/best-bids")
    public ResponseEntity<List<Bid>> getBestBids(@PathVariable UUID loadId) {
        return ResponseEntity.ok(bidService.getBestBids(loadId));
    }
}