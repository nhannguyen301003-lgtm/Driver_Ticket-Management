package com.example.demo.service;

import com.example.demo.entity.Driver;
import com.example.demo.repository.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DriverService {
    @Autowired
    private DriverRepository driverRepository;

    public List<Driver> searchDrivers(String name, String phone, String trip) {
        return driverRepository.searchFull(name, phone, trip);
    }

    public void saveDriver(Driver driver) {
        if (driver.getStatus() == null || driver.getStatus().isEmpty()) {
            driver.setStatus("Sẵn sàng");
        }
        driverRepository.save(driver);
    }

    // Cập nhật tài xế sang "Đang chạy" khi tạo vé
    public void updateDriverStatusFromTicket(String driverId, String tripInfo) {
        driverRepository.findById(driverId).ifPresent(driver -> {
            driver.setCurrentTrip(tripInfo);
            driver.setStatus("Đang chạy");
            driverRepository.save(driver);
        });
    }

    @Transactional // Đảm bảo xóa sạch các liên kết trước khi xóa tài xế
    public void deleteDriver(String id) {
        driverRepository.deleteById(id);
    }
}