-- Medical Office — base medical_office (installation complète v2)
-- Exécuter une fois dans MySQL.

CREATE DATABASE IF NOT EXISTS medical_office
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE medical_office;

CREATE TABLE IF NOT EXISTS medecins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    specialite VARCHAR(150),
    telephone VARCHAR(30),
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    photo_path VARCHAR(500) NULL,
    localisation VARCHAR(500) NULL,
    localisation_maps_url VARCHAR(1000) NULL,
    UNIQUE KEY uk_medecin_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    telephone VARCHAR(30),
    adresse VARCHAR(255),
    email VARCHAR(150) NULL,
    description_maladie TEXT NULL,
    medecin_id INT NOT NULL,
    CONSTRAINT fk_patient_medecin FOREIGN KEY (medecin_id) REFERENCES medecins (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rendez_vous (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_rdv DATE NOT NULL,
    heure TIME NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'planifie',
    patient_id INT NOT NULL,
    medecin_id INT NOT NULL,
    reminder_sent TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_rdv_patient FOREIGN KEY (patient_id) REFERENCES patients (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_rdv_medecin FOREIGN KEY (medecin_id) REFERENCES medecins (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
