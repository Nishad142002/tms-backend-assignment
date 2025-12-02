package com.nishadsheikh.tms.service;

import com.nishadsheikh.tms.dto.TransporterRequest;
import com.nishadsheikh.tms.entity.Transporter;
import com.nishadsheikh.tms.exception.ResourceNotFoundException;
import com.nishadsheikh.tms.repository.TransporterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransporterService {

    private final TransporterRepository transporterRepository;

    // 1. Create a Transporter
    @Transactional
    public Transporter registerTransporter(TransporterRequest request) {
        Transporter transporter = new Transporter();
        transporter.setCompanyName(request.getCompanyName());
        transporter.setRating(1.0); // Default rating
        return transporterRepository.save(transporter);
    }

    // 2. Get Transporter by ID
    public Transporter getTransporter(UUID id) {
        return transporterRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transporter not found"));
    }

}
