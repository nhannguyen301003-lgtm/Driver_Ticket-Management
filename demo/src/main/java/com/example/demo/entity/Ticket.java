package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "tickets")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;

    private String startLocation;
    private String endLocation;
    private String startDate;
    private String startTime;
    private Double price;
    private String vehicleType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "driver_id", referencedColumnName = "driverId")
    @OnDelete(action = OnDeleteAction.CASCADE) // Thêm dòng này để sửa lỗi 500 trong video của bạn
    private Driver driver;
}