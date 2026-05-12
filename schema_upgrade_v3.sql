-- Migration v3 : localisation + lien Google Maps (médecins)
-- Idempotent : n'ajoute les colonnes que si elles n'existent pas encore.
--
-- phpMyAdmin : 1) Cliquez sur la base "medical_office" à GAUCHE
--              2) Onglet SQL → collez TOUT ce fichier → Exécuter
--
-- Si vous n'êtes pas sur medical_office, la commande USE ci-dessous corrige la base active.

USE medical_office;

SET @c = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'medecins'
    AND COLUMN_NAME = 'localisation'
);
SET @sql = IF(@c = 0,
  'ALTER TABLE medecins ADD COLUMN localisation VARCHAR(500) NULL',
  'SELECT 1 AS localisation_deja_presente'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @c = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'medecins'
    AND COLUMN_NAME = 'localisation_maps_url'
);
SET @sql = IF(@c = 0,
  'ALTER TABLE medecins ADD COLUMN localisation_maps_url VARCHAR(1000) NULL',
  'SELECT 1 AS maps_url_deja_presente'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
