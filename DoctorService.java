package com.project.back_end.services;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentService.AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(
            DoctorRepository doctorRepository,
            AppointmentService.AppointmentRepository appointmentRepository,
            TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor saveDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor payload cannot be null");
        }
        return doctorRepository.save(doctor);
    }

    public List<String> getAvailableTimeSlots(Long doctorId, LocalDate date) {
        if (doctorId == null || date == null) {
            throw new IllegalArgumentException("Doctor ID and date are required");
        }
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

        List<String> configuredSlots = doctor.getAvailableTimes() != null
                ? new ArrayList<>(doctor.getAvailableTimes())
                : new ArrayList<>();

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        List<Appointment> bookedAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);

        Set<String> bookedTimes = bookedAppointments.stream()
                .map(Appointment::getAppointmentTime)
                .filter(t -> t != null)
                .map(t -> t.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")))
                .collect(Collectors.toSet());

        return configuredSlots.stream()
                .filter(slot -> !bookedTimes.contains(slot.trim()))
                .collect(Collectors.toList());
    }

    public List<Doctor> filterDoctors(String name, String specialty, LocalDate date, LocalTime time) {
        return doctorRepository.findAll().stream()
                .filter(doc -> name == null || name.isBlank()
                        || (doc.getFullName() != null && doc.getFullName().toLowerCase().contains(name.trim().toLowerCase())))
                .filter(doc -> specialty == null || specialty.isBlank()
                        || (doc.getSpecialty() != null && doc.getSpecialty().equalsIgnoreCase(specialty.trim())))
                .filter(doc -> {
                    if (time == null) {
                        return true;
                    }
                    String targetSlot = time.format(DateTimeFormatter.ofPattern("HH:mm"));
                    List<String> slots = (date != null && doc.getId() != null)
                            ? getAvailableTimeSlots(doc.getId(), date)
                            : doc.getAvailableTimes();
                    if (slots == null) {
                        return false;
                    }
                    for (String slot : slots) {
                        if (slot != null && slot.trim().equals(targetSlot)) {
                            return true;
                        }
                        try {
                            LocalTime parsedSlot = LocalTime.parse(slot.trim());
                            if (parsedSlot.equals(time)) {
                                return true;
                            }
                        } catch (DateTimeParseException ignored) {
                            // Ignore non-HH:mm label formatting when exact string match applies
                        }
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> validateLogin(String email, String password) {
        Map<String, Object> response = new LinkedHashMap<>();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            response.put("authenticated", false);
            response.put("message", "Email and password are required");
            return response;
        }

        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(email.trim());
        if (doctorOpt.isEmpty()) {
            response.put("authenticated", false);
            response.put("message", "Invalid doctor email or password");
            return response;
        }

        Doctor doctor = doctorOpt.get();
        boolean matches = password.equals(doctor.getPasswordHash())
                || matchesSha256OrBcryptStyle(password, doctor.getPasswordHash());

        if (!matches) {
            response.put("authenticated", false);
            response.put("message", "Invalid doctor email or password");
            return response;
        }

        String token = tokenService.generateToken(doctor.getEmail());
        response.put("authenticated", true);
        response.put("message", "Doctor login successful");
        response.put("token", token);
        response.put("doctorId", doctor.getId());
        response.put("fullName", doctor.getFullName());
        response.put("specialty", doctor
