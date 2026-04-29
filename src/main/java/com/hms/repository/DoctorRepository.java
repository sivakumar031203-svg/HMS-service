package com.hms.repository;

import com.hms.entity.Doctor;
import com.hms.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    List<Doctor> findBySpecialization(String specialization);

    List<Doctor> findByAvailableTrue();

    boolean existsByLicenseNumber(String licenseNumber);

    @Query("SELECT d FROM Doctor d WHERE " +
            "d.specialization = :spec AND d.available = true " +
            "AND d.consultationFee <= :maxFee " +
            "ORDER BY d.consultationFee ASC")
    List<Doctor> findAvailableDoctorsBySpecAndFee(
            @Param("spec") String specialization,
            @Param("maxFee") java.math.BigDecimal maxFee
    );

}