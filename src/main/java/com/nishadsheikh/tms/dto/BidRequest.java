package com.nishadsheikh.tms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class BidRequest {
    @NotNull(message = "Load ID is required")
    private UUID loadId;

    @NotNull(message = "Transporter ID is required")
    private UUID transporterId;

    @NotNull(message = "Rate is required")
    private Double proposedRate;

    // Default value 1 if not sent, but allows bidding for multiple trucks
    private Integer trucksOffered = 1;
}
