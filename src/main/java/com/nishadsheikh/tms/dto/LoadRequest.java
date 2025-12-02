package com.nishadsheikh.tms.dto;

import com.nishadsheikh.tms.enums.WeightUnit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LoadRequest {
    @NotBlank(message = "Shipper ID is required")
    private String shipperId;

    @NotBlank(message = "Loading Point is required")
    private String loadingCity;

    @NotBlank(message = "Unloading Point is required")
    private String unloadingCity;

    @NotNull(message = "Product Type is required")
    private String productType;

    @NotNull(message = "Truck Type is required")
    private String truckType;

    @NotNull(message = "No of Trucks cannot be null")
    private Integer noOfTrucks;

    @NotNull(message = "Weight is required")
    private Double weight;

    private WeightUnit weightUnit;

    private LocalDateTime loadingDate;
}
