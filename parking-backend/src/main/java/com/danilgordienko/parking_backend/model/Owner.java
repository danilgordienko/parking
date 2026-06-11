package com.danilgordienko.parking_backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Owner {
    private Long id;
    private String fullName;
    private String phone;
    private LocalDateTime created_at;
}
