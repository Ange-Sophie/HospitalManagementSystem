CREATE DATABASE IF NOT EXISTS hospital_management_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE hospital_management_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    active BIT(1) NOT NULL DEFAULT b'1',
    google_subject VARCHAR(255) NULL,
    created_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS user_roles (
                                          user_id BIGINT NOT NULL,
                                          role VARCHAR(255) NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS department (
                                          id BIGINT NOT NULL AUTO_INCREMENT,
                                          name VARCHAR(255) NOT NULL,
    description VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_department_name (name)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS patients (
                                        id BIGINT NOT NULL AUTO_INCREMENT,
                                        patient_number VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    date_of_birth DATE NULL,
    phone VARCHAR(255) NULL,
    address VARCHAR(255) NULL,
    gender VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_patients_patient_number (patient_number),
    UNIQUE KEY uk_patients_user (user_id),
    CONSTRAINT fk_patients_user FOREIGN KEY (user_id)
    REFERENCES users (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS doctors (
                                       id BIGINT NOT NULL AUTO_INCREMENT,
                                       user_id BIGINT NOT NULL,
                                       department_id BIGINT NULL,
                                       specialization VARCHAR(255) NULL,
    license_number VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_doctors_user (user_id),
    CONSTRAINT fk_doctors_user FOREIGN KEY (user_id)
    REFERENCES users (id),
    CONSTRAINT fk_doctors_department FOREIGN KEY (department_id)
    REFERENCES department (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS appointments (
                                            id BIGINT NOT NULL AUTO_INCREMENT,
                                            patient_id BIGINT NOT NULL,
                                            doctor_id BIGINT NOT NULL,
                                            appointment_time DATETIME(6) NOT NULL,
    status VARCHAR(255) NULL,
    reason VARCHAR(255) NULL,
    PRIMARY KEY (id),
    KEY idx_appointments_patient (patient_id),
    KEY idx_appointments_doctor_time (doctor_id, appointment_time),
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id)
    REFERENCES patients (id),
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id)
    REFERENCES doctors (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS medical_records (
                                               id BIGINT NOT NULL AUTO_INCREMENT,
                                               patient_id BIGINT NOT NULL,
                                               doctor_id BIGINT NOT NULL,
                                               diagnosis VARCHAR(4000) NOT NULL,
    notes VARCHAR(4000) NULL,
    created_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    KEY idx_medical_records_patient (patient_id),
    KEY idx_medical_records_doctor (doctor_id),
    CONSTRAINT fk_medical_records_patient FOREIGN KEY (patient_id)
    REFERENCES patients (id),
    CONSTRAINT fk_medical_records_doctor FOREIGN KEY (doctor_id)
    REFERENCES doctors (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS prescriptions (
                                             id BIGINT NOT NULL AUTO_INCREMENT,
                                             medical_record_id BIGINT NOT NULL,
                                             medication VARCHAR(255) NOT NULL,
    dosage VARCHAR(255) NULL,
    instructions VARCHAR(255) NULL,
    PRIMARY KEY (id),
    KEY idx_prescriptions_medical_record (medical_record_id),
    CONSTRAINT fk_prescriptions_medical_record FOREIGN KEY (medical_record_id)
    REFERENCES medical_records (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;


INSERT IGNORE INTO department (name, description) VALUES
    ('General Medicine', 'General medical consultations'),
    ('Pediatrics', 'Medical care for infants, children and adolescents'),
    ('Cardiology', 'Heart and cardiovascular care'),
    ('Dermatology', 'Skin, hair and nail care'),
    ('Emergency', 'Emergency and urgent medical care');