-- Migration v2 (bases créées avec l'ancien schéma sans auth).
-- Exécuter manuellement si besoin ; en cas d'erreur "Duplicate column", ignorer la ligne concernée.

USE medical_office;

ALTER TABLE medecins ADD COLUMN password_hash VARCHAR(255) NULL AFTER email;
ALTER TABLE medecins ADD COLUMN photo_path VARCHAR(500) NULL AFTER password_hash;

ALTER TABLE patients ADD COLUMN email VARCHAR(150) NULL AFTER adresse;
ALTER TABLE patients ADD COLUMN description_maladie TEXT NULL AFTER email;
ALTER TABLE patients ADD COLUMN medecin_id INT NULL AFTER description_maladie;

UPDATE patients p
SET medecin_id = (SELECT id FROM medecins m ORDER BY m.id LIMIT 1)
WHERE p.medecin_id IS NULL
  AND EXISTS (SELECT 1 FROM medecins LIMIT 1);

ALTER TABLE patients MODIFY medecin_id INT NOT NULL;
ALTER TABLE patients ADD CONSTRAINT fk_patient_medecin FOREIGN KEY (medecin_id) REFERENCES medecins (id)
    ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE rendez_vous ADD COLUMN reminder_sent TINYINT(1) NOT NULL DEFAULT 0 AFTER medecin_id;

-- Index unique e-mail médecin (échoue si doublons : nettoyer les doublons d'abord)
ALTER TABLE medecins ADD UNIQUE KEY uk_medecin_email (email);
