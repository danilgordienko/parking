package com.danilgordienko.parking_backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CarWithOwner {
    private Long id;
    private String number;
    private String brand;
    private String owner;
    private LocalDateTime createdAt;
}
