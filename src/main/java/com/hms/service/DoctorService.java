package com.hms.service;

import com.hms.dto.request.CreateTimeSlotRequest;
import com.hms.dto.request.DoctorRegistrationRequest;
import com.hms.dto.request.UpdateDoctorRequest;
import com.hms.dto.response.DoctorResponse;
import com.hms.dto.response.TimeSlotResponse;
import com.hms.entity.Doctor;
import com.hms.entity.Role;
import com.hms.entity.TimeSlot;
import com.hms.entity.User;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.DoctorRepository;
import com.hms.repository.TimeSlotRepository;
import com.hms.repository.UserRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Builder
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TimeSlotRepository timeSlotRepository;

    @Transactional
    public DoctorResponse registerDoctor(DoctorRegistrationRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered: " + request.getEmail());
        }

        if (doctorRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new DuplicateResourceException(
                    "License number already exists: " + request.getLicenseNumber());
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.DOCTOR)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .user(savedUser)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .specialization(request.getSpecialization())
                .licenseNumber(request.getLicenseNumber())
                .phone(request.getPhone())
                .consultationFee(request.getConsultationFee())
                .experienceYears(request.getExperienceYears())
                .available(true)
                .build();

        Doctor savedDoctor = doctorRepository.save(doctor);

        return mapToResponse(savedDoctor);
    }



    @Transactional
    public DoctorResponse updateDoctor(Long id, UpdateDoctorRequest request) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + id));

        doctor.setPhone(request.getPhone());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setAvailable(request.getAvailable());

        Doctor saved = doctorRepository.save(doctor);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteDoctor(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + id));

        User user = doctor.getUser();
        user.setActive(false);
        userRepository.save(user);
    }


    @Transactional(readOnly = true)
    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + id));
        return mapToResponse(doctor);
    }

    private DoctorResponse mapToResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .firstName(doctor.getFirstName())
                .lastName(doctor.getLastName())
                .specialization(doctor.getSpecialization())
                .phone(doctor.getPhone())
                .consultationFee(doctor.getConsultationFee())
                .experienceYears(doctor.getExperienceYears())
                .available(doctor.isAvailable())
                .build();
    }

    public List<TimeSlotResponse> getDoctorSlots(Long id, LocalDate date) {

        if (!doctorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }

        return timeSlotRepository
                .findByDoctorIdAndSlotDateAndBookedFalse(id, date)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private TimeSlotResponse mapToDto(TimeSlot slot) {
        return TimeSlotResponse.builder()
                .slotId(slot.getId())
                .date(slot.getSlotDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .build();
    }

    @Transactional
    public void createSlot(Long doctorId, CreateTimeSlotRequest dto) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + doctorId));

        if (dto.getEndTime().isBefore(dto.getStartTime())
                || dto.getEndTime().equals(dto.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        boolean exists = timeSlotRepository
                .existsByDoctorIdAndSlotDateAndStartTime(
                        doctorId,
                        dto.getSlotDate(),
                        dto.getStartTime()
                );

        if (exists) {
            throw new IllegalStateException("Slot already exists for this time");
        }

        TimeSlot slot = TimeSlot.builder()
                .doctor(doctor)
                .slotDate(dto.getSlotDate())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .booked(false)
                .build();

        timeSlotRepository.save(slot);
    }

}