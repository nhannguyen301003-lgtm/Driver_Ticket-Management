package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "drivers")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Driver {
    @Id
    private String driverId;
    private String driverName;
    private String numberPhone;
    private String licenseType; 
    private String currentTrip; // Đổi từ số sang chuỗi (VD: SG-ĐL)
    private String status;      
}