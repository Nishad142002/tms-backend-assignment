package com.nishadsheikh.tms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TransporterRequest {
    @NotBlank(message = "Company Name is required")
    private String companyName;
}
