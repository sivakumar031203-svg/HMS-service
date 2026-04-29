package com.hms.repository;

import com.hms.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByDoctorIdAndSlotDateAndBookedFalse(
            Long doctorId, LocalDate slotDate);

    @Query("SELECT ts FROM TimeSlot ts WHERE ts.doctor.id = :doctorId " +
            "AND ts.slotDate >= :fromDate AND ts.booked = false " +
            "ORDER BY ts.slotDate, ts.startTime")
    List<TimeSlot> findAvailableSlots(
            @Param("doctorId") Long doctorId,
            @Param("fromDate") LocalDate fromDate
    );

    List<TimeSlot> findByDoctorIdAndSlotDate(Long doctorId, LocalDate slotDate);

    boolean existsByDoctorIdAndSlotDateAndStartTime(
            Long doctorId,
            LocalDate slotDate,
            LocalTime startTime
    );
}