package com.hms.service;

import com.hms.dto.request.BookAppointmentRequest;
import com.hms.dto.response.AppointmentResponse;
import com.hms.entity.*;
import com.hms.exception.*;
import com.hms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PatientRepository patientRepository;

    @Transactional
    public AppointmentResponse bookAppointment(
            Long patientId,
            BookAppointmentRequest request) {

        // Step 1: Verify patient exists
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + patientId));

        // Step 2: Fetch and lock the slot
        TimeSlot slot = timeSlotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Time slot not found with id: " + request.getSlotId()));

        // Step 3: Check if slot is available (application-level check)
        if (slot.isBooked()) {
            throw new SlotUnavailableException(
                    "This slot is already booked. Please choose another slot.");
            // Returns 409 via GlobalExceptionHandler
        }

        // Step 4: Mark slot as booked
        slot.setBooked(true);
        timeSlotRepository.save(slot);
        // @Transactional ensures: if step 5 fails, this reverts too

        // Step 5: Create appointment
        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(slot.getDoctor())
                // Get doctor FROM the slot — source of truth
                .slot(slot)
                .status(AppointmentStatus.PENDING)
                .symptoms(request.getSymptoms())
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        return mapToResponse(saved);
    }

    @Transactional
    public AppointmentResponse updateStatus(
            Long appointmentId,
            AppointmentStatus newStatus) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found: " + appointmentId));

        // State machine validation — enforce valid transitions
        validateStatusTransition(appointment.getStatus(), newStatus);

        // If cancelling — free up the slot
        if (newStatus == AppointmentStatus.CANCELLED) {
            TimeSlot slot = appointment.getSlot();
            slot.setBooked(false);
            timeSlotRepository.save(slot);
            // Slot is now available for other patients to book
        }

        appointment.setStatus(newStatus);
        return mapToResponse(appointmentRepository.save(appointment));
    }

    // ── State Machine Logic ──
    private void validateStatusTransition(
            AppointmentStatus current,
            AppointmentStatus next) {

        boolean valid = switch (current) {
            case PENDING   -> next == AppointmentStatus.CONFIRMED
                    || next == AppointmentStatus.CANCELLED;
            case CONFIRMED -> next == AppointmentStatus.COMPLETED
                    || next == AppointmentStatus.CANCELLED;
            case COMPLETED -> false; // terminal state — no transitions out
            case CANCELLED -> false; // terminal state — no transitions out
        };

        if (!valid) {
            throw new InvalidStatusTransitionException(
                    "Cannot transition from " + current + " to " + next);
            // Returns 400 — bad request, invalid business operation
        }
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository
                .findPatientAppointmentsWithDetails(patientId)
                // Uses JOIN FETCH — one query, no N+1 problem
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Entity → DTO mapping ──
    private AppointmentResponse mapToResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .patientId(a.getPatient().getId())
                .patientName(
                        a.getPatient().getFirstName() + " " + a.getPatient().getLastName())
                .doctorId(a.getDoctor().getId())
                .doctorName(
                        a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName())
                .specialization(a.getDoctor().getSpecialization())
                .appointmentDate(a.getSlot().getSlotDate())
                .startTime(a.getSlot().getStartTime())
                .endTime(a.getSlot().getEndTime())
                .status(a.getStatus())
                .symptoms(a.getSymptoms())
                .notes(a.getNotes())
                .bookedAt(a.getBookedAt())
                .build();
    }
}