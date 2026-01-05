package com.fooddelivery.delivery.repository;

import com.fooddelivery.delivery.model.Driver;
import com.fooddelivery.delivery.model.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    List<Driver> findByStatus(DriverStatus status);
}
