package com.hapms.bloodbank.repository;

import com.hapms.bloodbank.model.BloodUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BloodInventoryRepository extends JpaRepository<BloodUnit, Long> {

    @Query("SELECT b FROM BloodUnit b WHERE b.bloodType = :bloodType AND b.status = 'AVAILABLE'")
    List<BloodUnit> findAvailableByBloodType(@Param("bloodType") String bloodType);

    @Query("SELECT COUNT(b) FROM BloodUnit b WHERE b.bloodType = :bloodType AND b.status = 'AVAILABLE'")
    long countAvailableByBloodType(@Param("bloodType") String bloodType);

    @Query("SELECT b FROM BloodUnit b WHERE b.expirationDate <= :cutoffDate AND b.status = 'AVAILABLE'")
    List<BloodUnit> findExpiringBefore(@Param("cutoffDate") LocalDate cutoffDate);
}
