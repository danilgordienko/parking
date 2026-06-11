package com.danilgordienko.parking_backend.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OwnerDto {
    private Long id;

    @JsonProperty("full_name")
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "[0-9]{11}$",
            message = "Phone number wrong format"
    )
    private String phone;
}
