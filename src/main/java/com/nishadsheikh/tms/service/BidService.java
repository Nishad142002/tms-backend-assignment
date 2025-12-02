package com.nishadsheikh.tms.service;

import com.nishadsheikh.tms.dto.BidRequest;
import com.nishadsheikh.tms.entity.*;
import com.nishadsheikh.tms.enums.BidStatus;
import com.nishadsheikh.tms.enums.LoadStatus;
import com.nishadsheikh.tms.exception.InsufficientCapacityException;
import com.nishadsheikh.tms.exception.InvalidStatusTransitionException;
import com.nishadsheikh.tms.exception.ResourceNotFoundException;
import com.nishadsheikh.tms.repository.BidRepository;
import com.nishadsheikh.tms.repository.LoadRepository;
import com.nishadsheikh.tms.repository.TransporterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BidService {

    private final BidRepository bidRepository;
    private final LoadRepository loadRepository;
    private final TransporterRepository transporterRepository;

    // Place a Bid (Validates Capacity)
    @Transactional
    public Bid placeBid(BidRequest request) {
        // 1. Fetch Load & Transporter
        Load load = loadRepository.findById(request.getLoadId())
                .orElseThrow(() -> new ResourceNotFoundException("Load not found"));

        Transporter transporter = transporterRepository.findById(request.getTransporterId())
                .orElseThrow(() -> new ResourceNotFoundException("Transporter not found"));

        // 2. Validate Load Status Cannot bid if Cancelled or Booked
        if (load.getStatus() == LoadStatus.CANCELLED || load.getStatus() == LoadStatus.BOOKED) {
            throw new InvalidStatusTransitionException("Cannot bid on a load that is " + load.getStatus());
        }

        // 3. Check Transporter Capacity
        TransporterCapacity capacity = transporter.getCapacities().stream()
                .filter(c -> c.getTruckType().equals(load.getTruckType())) // Must match load's truck type
                .findFirst()
                .orElseThrow(() -> new InsufficientCapacityException("Transporter has no trucks of type: " + load.getTruckType()));

        if (request.getTrucksOffered() > capacity.getTotalCount()) {
            throw new InsufficientCapacityException("Transporter only has " + capacity.getTotalCount() + " trucks available.");
        }

        // 4. Create Bid
        Bid bid = new Bid();
        bid.setLoad(load);
        bid.setTransporter(transporter);
        bid.setProposedRate(request.getProposedRate());
        bid.setTrucksOffered(request.getTrucksOffered());
        bid.setStatus(BidStatus.PENDING);

        // 5. Status Transition POSTED -> OPEN_FOR_BIDS on first bid
        if (load.getStatus() == LoadStatus.POSTED) {
            load.setStatus(LoadStatus.OPEN_FOR_BIDS);
            loadRepository.save(load);
        }

        return bidRepository.save(bid);
    }

    // Best Bid Calculation
    // Score = (1 / rate) * 0.7 + (rating / 5) * 0.3
    public List<Bid> getBestBids(UUID loadId) {
        List<Bid> bids = bidRepository.findByLoad_LoadId(loadId);

        return bids.stream()
                .sorted(Comparator.comparingDouble(this::calculateScore).reversed()) // Sort Descending (High score first)
                .collect(Collectors.toList());
    }

    private double calculateScore(Bid bid) {
        double rateScore = (1.0 / bid.getProposedRate()) * 0.7;
        double ratingScore = (bid.getTransporter().getRating() / 5.0) * 0.3;
        return rateScore + ratingScore;
    }

    // Filter Bids
    public List<Bid> getBids(UUID loadId, UUID transporterId, BidStatus status) {
        return bidRepository.findBids(loadId, transporterId, status);
    }

    // Get Bid Details
    public Bid getBidById(UUID bidId) {
        return bidRepository.findById(bidId)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found with ID: " + bidId));
    }

    // Reject Bid
    @Transactional
    public void rejectBid(UUID bidId) {
        Bid bid = getBidById(bidId);

        if (bid.getStatus() != BidStatus.PENDING) {
            throw new InvalidStatusTransitionException("Can only reject PENDING bids.");
        }

        bid.setStatus(BidStatus.REJECTED);
        bidRepository.save(bid);
    }

}
