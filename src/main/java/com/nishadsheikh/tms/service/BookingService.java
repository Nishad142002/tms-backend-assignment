package com.nishadsheikh.tms.service;

import com.nishadsheikh.tms.entity.*;
import com.nishadsheikh.tms.enums.BidStatus;
import com.nishadsheikh.tms.enums.BookingStatus;
import com.nishadsheikh.tms.enums.LoadStatus;
import com.nishadsheikh.tms.exception.InsufficientCapacityException;
import com.nishadsheikh.tms.exception.InvalidStatusTransitionException;
import com.nishadsheikh.tms.exception.LoadAlreadyBookedException;
import com.nishadsheikh.tms.exception.ResourceNotFoundException;
import com.nishadsheikh.tms.repository.BidRepository;
import com.nishadsheikh.tms.repository.BookingRepository;
import com.nishadsheikh.tms.repository.LoadRepository;
import com.nishadsheikh.tms.repository.TransporterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final LoadRepository loadRepository;
    private final BidRepository bidRepository;
    private final TransporterRepository transporterRepository;

    // Accept Bid
    @Transactional
    public Booking acceptBid(UUID bidId) {
        try {
            // 1. Fetch Bid
            Bid bid = bidRepository.findById(bidId)
                    .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));
            Load load = bid.getLoad();
            Transporter transporter = bid.getTransporter();

            // 2. Calculate Remaining Trucks
            Integer allocatedSoFar = bookingRepository.findAll().stream()
                    .filter(b -> b.getLoad().getLoadId().equals(load.getLoadId()) && b.getStatus() == BookingStatus.CONFIRMED)
                    .mapToInt(Booking::getAllocatedTrucks)
                    .sum();

            int remainingTrucks = load.getNoOfTrucks() - allocatedSoFar;

            if (remainingTrucks <= 0) {
                throw new LoadAlreadyBookedException("Load is already fully booked.");
            }

            // 3. Determine allocation
            int trucksToAllocate = Math.min(bid.getTrucksOffered(), remainingTrucks);

            // 4. Deduct from Transporter Capacity
            TransporterCapacity capacity = transporter.getCapacities().stream()
                    .filter(c -> c.getTruckType().equals(load.getTruckType()))
                    .findFirst()
                    .orElseThrow(() -> new InsufficientCapacityException("Capacity data missing"));

            if (capacity.getTotalCount() < trucksToAllocate) {
                throw new InsufficientCapacityException("Transporter no longer has capacity.");
            }
            capacity.setTotalCount(capacity.getTotalCount() - trucksToAllocate);
            transporterRepository.save(transporter);

            // 5. Create Booking
            Booking booking = new Booking();
            booking.setLoad(load);
            booking.setBid(bid);
            booking.setTransporter(transporter);
            booking.setAllocatedTrucks(trucksToAllocate);
            booking.setFinalRate(bid.getProposedRate());
            booking.setStatus(BookingStatus.CONFIRMED);

            // Update Bid Status
            bid.setStatus(BidStatus.ACCEPTED);
            bidRepository.save(bid);

            // 6. Update Load Status
            if (remainingTrucks - trucksToAllocate == 0) {
                load.setStatus(LoadStatus.BOOKED);
            }

            // Saving load triggers
            loadRepository.save(load);

            return bookingRepository.save(booking);

        } catch (ObjectOptimisticLockingFailureException e) {

            throw new LoadAlreadyBookedException("Someone else booked this load just now. Please try again.");
        }
    }

    // Get Booking Details
    public Booking getBookingById(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    // Cancel Booking
    @Transactional
    public void cancelBooking(UUID bookingId) {
        Booking booking = getBookingById(bookingId);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidStatusTransitionException("Booking is already cancelled.");
        }

        // 1. Update Booking Status
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // 2. Restore Trucks to Transporter
        Transporter transporter = booking.getTransporter();
        Load load = booking.getLoad();

        TransporterCapacity capacity = transporter.getCapacities().stream()
                .filter(c -> c.getTruckType().equals(load.getTruckType()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Capacity info missing"));

        capacity.setTotalCount(capacity.getTotalCount() + booking.getAllocatedTrucks());
        transporterRepository.save(transporter);

        // 3. Update Load Status (Rule 2 & 3)
        if (load.getStatus() == LoadStatus.BOOKED) {
            load.setStatus(LoadStatus.OPEN_FOR_BIDS);
            loadRepository.save(load);
        }
    }
}