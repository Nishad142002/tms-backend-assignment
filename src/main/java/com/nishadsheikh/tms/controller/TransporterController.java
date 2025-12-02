package com.nishadsheikh.tms.controller;

import com.nishadsheikh.tms.dto.TransporterRequest;
import com.nishadsheikh.tms.entity.Transporter;
import com.nishadsheikh.tms.entity.TransporterCapacity;
import com.nishadsheikh.tms.service.TransporterService;
import com.nishadsheikh.tms.repository.TransporterRepository;
import com.nishadsheikh.tms.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/transporter")
@RequiredArgsConstructor
public class TransporterController {

    private final TransporterService transporterService;
    private final TransporterRepository transporterRepository;

    // 1. Register Transport
    @PostMapping
    public ResponseEntity<Transporter> registerTransporter(@Valid @RequestBody TransporterRequest request) {
        return new ResponseEntity<>(transporterService.registerTransporter(request), HttpStatus.CREATED);
    }

    // 2. Get Trasnporter
    @GetMapping("/{id}")
    public ResponseEntity<Transporter> getTransporter(@PathVariable UUID id) {
        return ResponseEntity.ok(transporterService.getTransporter(id));
    }

    // 3. Update trucks
    @PutMapping("/{id}/trucks")
    public ResponseEntity<Transporter> updateCapacity(
            @PathVariable UUID id,
            @RequestParam String type,
            @RequestParam int count) {

        Transporter transporter = transporterService.getTransporter(id);

        TransporterCapacity capacity = transporter.getCapacities().stream()
                .filter(c -> c.getTruckType().equalsIgnoreCase(type))
                .findFirst()
                .orElse(new TransporterCapacity());

        if (capacity.getId() == null) {
            capacity.setTransporter(transporter);
            capacity.setTruckType(type);
            transporter.getCapacities().add(capacity);
        }

        capacity.setTotalCount(count);
        return ResponseEntity.ok(transporterRepository.save(transporter));
    }
}
