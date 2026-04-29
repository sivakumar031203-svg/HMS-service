package com.hms.controller;

import com.hms.dto.request.CreateTimeSlotRequest;
import com.hms.dto.request.DoctorRegistrationRequest;
import com.hms.dto.request.UpdateDoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.dto.response.TimeSlotResponse;
import com.hms.entity.TimeSlot;
import com.hms.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping
    public ResponseEntity<DoctorResponse> registerDoctor(
            @RequestBody @Valid DoctorRegistrationRequest request) {

        DoctorResponse response = doctorService.registerDoctor(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable Long id,
            @RequestBody @Valid UpdateDoctorRequest request) {

        return ResponseEntity.ok(doctorService.updateDoctor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }



    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctorById(
            @PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }


    @GetMapping("/{id}/slots")
    public ResponseEntity<List<TimeSlotResponse>> getDoctorSlots(
            @PathVariable Long id,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(doctorService.getDoctorSlots(id, date));
    }

    @PostMapping("/{id}/slots")
    public ResponseEntity<Void> createSlot(
            @PathVariable Long id,
            @RequestBody @Valid CreateTimeSlotRequest dto) {
        doctorService.createSlot(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}