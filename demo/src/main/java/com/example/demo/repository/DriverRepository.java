package com.example.demo.repository;

import com.example.demo.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DriverRepository extends JpaRepository<Driver, String> {
    
    @Query("SELECT d FROM Driver d WHERE " +
           "(:name IS NULL OR :name = '' OR LOWER(d.driverName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:phone IS NULL OR :phone = '' OR d.numberPhone LIKE CONCAT('%', :phone, '%')) AND " +
           "(:trip IS NULL OR :trip = '' OR LOWER(d.currentTrip) LIKE LOWER(CONCAT('%', :trip, '%')))")
    List<Driver> searchFull(@Param("name") String name, 
                            @Param("phone") String phone, 
                            @Param("trip") String trip);
}