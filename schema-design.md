# MySQL Database Schema Design — Smart Clinic Management System

## Overview
This schema models the relational core of the **Smart Clinic Management System** in MySQL, supporting administrator onboarding, doctor profiles and availability slots, patient records, appointment bookings, and appointment reporting.

---

## Tables and Relationships

### Relationship Summary
- `admin` (`1` : `N` via logical audit/management association) manages clinic operations and doctor onboarding.
- `doctor` (`1` : `N`) `doctor_available_times` (`doctor_id` foreign key).
- `doctor` (`1` : `N`) `appointment` (`doctor_id` foreign key).
- `patient` (`1` : `N`) `appointment` (`patient_id` foreign key).

---

## DDL (`CREATE TABLE` Statements)

```sql
CREATE DATABASE IF NOT EXISTS smart_clinic;
USE smart_clinic;

CREATE TABLE admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(25),
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE patient (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(25) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(20),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE doctor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(25),
    password_hash VARCHAR(255) NOT NULL,
    specialty VARCHAR(100) NOT NULL,
    consultation_fee DECIMAL(10, 2) NOT NULL DEFAULT 50.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE doctor_available_times (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    available_slot VARCHAR(40) NOT NULL,
    CONSTRAINT fk_doctor_available_times_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctor(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    UNIQUE KEY uq_doctor_slot (doctor_id, available_slot)
);

CREATE TABLE appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    appointment_time DATETIME NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    reason VARCHAR(255),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctor(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    INDEX idx_appointment_doctor_time (doctor_id, appointment_time),
    INDEX idx_appointment_patient (patient_id)
);
