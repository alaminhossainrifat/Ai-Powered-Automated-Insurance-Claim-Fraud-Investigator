package com.alaminhossainrifat.fraud_investigator_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ClaimRequest {

    @NotBlank
    private String vehicleNumber;

    private String chassisNumber;

    @NotNull
    private LocalDate accidentDate;

    @NotBlank
    private String accidentLocation;
}