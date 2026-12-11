package com.project.back_end.controllers;

import com.project.back_end.services.TokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/prescriptions")
public class PrescriptionController {

    private final TokenService tokenService;
    private final Map<Long, PrescriptionRecord> prescriptionStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public PrescriptionController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<?> createPrescription(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody PrescriptionRequest request) {
        if (!isTokenValid(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "status", "error",
                            "message", "Invalid or missing authorization token"));
        }

        if (request.getMedications() == null || request.getMedications().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "status", "error",
                            "message", "At least one medication entry is required"));
        }

        Long prescriptionId = idGenerator.getAndIncrement();
        PrescriptionRecord saved = new PrescriptionRecord(
                prescriptionId,
                request.getAppointmentId(),
                request.getDoctorId(),
                request.getPatientId(),
                request.getMedications(),
                request.getInstructions(),
                LocalDateTime.now());
        prescriptionStore.put(prescriptionId, saved);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "status", "success",
                        "message", "Prescription saved successfully",
                        "prescription", saved));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getPrescriptionsByPatient(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long patientId) {
        if (!isTokenValid(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "status", "error",
                            "message", "Invalid or missing authorization token"));
        }

        List<PrescriptionRecord> results = new ArrayList<>();
        for (PrescriptionRecord record : prescriptionStore.values()) {
            if (patientId.equals(record.patientId())) {
                results.add(record);
            }
        }
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "patientId", patientId,
                "prescriptions", results));
    }

    private boolean isTokenValid(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return false;
        }
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7).trim() : authHeader.trim();
        return tokenService.validateToken(token);
    }

    public static class PrescriptionRequest {
        @NotNull(message = "Appointment ID is required")
        @Positive(message = "Appointment ID must be positive")
        private Long appointmentId;

        @NotNull(message = "Doctor ID is required")
        @Positive(message = "Doctor ID must be positive")
        private Long doctorId;

        @NotNull(message = "Patient ID is required")
        @Positive(message = "Patient ID must be positive")
        private Long patientId;

        @NotNull(message = "Medications list is required")
        private List<String> medications;

        @NotBlank(message = "Usage instructions are required")
        private String instructions;

        public Long getAppointmentId() {
            return appointmentId;
        }

        public void setAppointmentId(Long appointmentId) {
            this.appointmentId = appointmentId;
        }

        public Long getDoctorId() {
            return doctorId;
        }

        public void setDoctorId(Long doctorId) {
            this.doctorId = doctorId;
        }

        public Long getPatientId() {
            return patientId;
        }

        public void setPatientId(Long patientId) {
            this.patientId = patientId;
        }

        public List<String> getMedications() {
            return medications;
        }

        public void setMedications(List<String> medications) {
            this.medications = medications;
        }

        public String getInstructions() {
            return instructions;
        }

        public void setInstructions(String instructions) {
            this.instructions = instructions;
        }
    }

    public record PrescriptionRecord(
            Long id,
            Long appointmentId,
            Long doctorId,
            Long patientId,
            List<String> medications,
            String instructions,
            LocalDateTime issuedAt) {
    }
}
