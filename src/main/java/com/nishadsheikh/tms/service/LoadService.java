package com.nishadsheikh.tms.service;

import com.nishadsheikh.tms.dto.LoadRequest;
import com.nishadsheikh.tms.entity.Load;
import com.nishadsheikh.tms.enums.LoadStatus;
import com.nishadsheikh.tms.enums.WeightUnit;
import com.nishadsheikh.tms.exception.ResourceNotFoundException;
import com.nishadsheikh.tms.repository.LoadRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoadService {

    private final LoadRepository loadRepository;

    // 1. Create Load
    @Transactional
    public Load createLoad(LoadRequest request) {
        Load load = new Load();
        load.setShipperId(request.getShipperId());

        load.setLoadingCity(request.getLoadingCity());
        load.setUnloadingCity(request.getUnloadingCity());
        load.setProductType(request.getProductType());
        load.setTruckType(request.getTruckType());
        load.setNoOfTrucks(request.getNoOfTrucks());
        load.setWeight(request.getWeight());

        // Default to KG if null
        load.setWeightUnit(request.getWeightUnit() != null ? request.getWeightUnit() : WeightUnit.KG);
        load.setLoadingDate(request.getLoadingDate());

        load.setStatus(LoadStatus.POSTED);

        return loadRepository.save(load);
    }

    // 2. Get All Loads
    public Page<Load> getLoads(String shipperId, LoadStatus status, Pageable pageable) {
        if (shipperId != null && status != null) {
            return loadRepository.findByShipperIdAndStatus(shipperId, status, pageable);
        } else if (shipperId != null) {
            return loadRepository.findByShipperId(shipperId, pageable);
        }
        return loadRepository.findAll(pageable);
    }

    // 3. Get Load by ID
    public Load getLoadById(UUID loadId) {
        return loadRepository.findById(loadId)
                .orElseThrow(() -> new ResourceNotFoundException("Load not found with ID: " + loadId));
    }

    // 4. Cancel Load
    @Transactional
    public void cancelLoad(UUID loadId) {
        Load load = getLoadById(loadId);

        if (load.getStatus() == LoadStatus.BOOKED) {
            throw new ResourceNotFoundException("Cannot cancel a load that is already BOOKED");
        }

        load.setStatus(LoadStatus.CANCELLED);
        loadRepository.save(load);
    }
}
