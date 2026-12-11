-- ============================================================
-- Migration: add multi-crop yield + disaster compensation fields
-- Safe to run on an EXISTING database - does not drop any data.
-- Run ONCE: mysql -u root -p farmer_portal_v3_db < database/migration.sql
-- ============================================================

USE farmer_portal_v3_db;

ALTER TABLE disaster_reports ADD COLUMN crop_type VARCHAR(80) AFTER disaster_type;
ALTER TABLE disaster_reports ADD COLUMN acres_affected DECIMAL(8,2) AFTER crop_type;
ALTER TABLE disaster_reports ADD COLUMN quantity_lost_kg DECIMAL(12,2) AFTER acres_affected;
ALTER TABLE disaster_reports ADD COLUMN aadhaar_number VARCHAR(20) AFTER photo_url;
ALTER TABLE disaster_reports ADD COLUMN phone_number VARCHAR(15) AFTER aadhaar_number;
ALTER TABLE disaster_reports ADD COLUMN compensation_amount DECIMAL(12,2) AFTER status;
ALTER TABLE disaster_reports ADD COLUMN reviewed_at TIMESTAMP NULL AFTER compensation_amount;

ALTER TABLE disaster_reports MODIFY disaster_type
    ENUM('FLOOD','DROUGHT','PEST','FIRE','STORM','HAIL','TSUNAMI','OTHER') NOT NULL;

CREATE TABLE IF NOT EXISTS crop_yield (
    crop_id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    crop_name           VARCHAR(50) NOT NULL,
    season              ENUM('kharif','rabi') NOT NULL,
    soil_type           ENUM('alluvial','clay','loamy','sandy') NOT NULL,
    avg_rainfall_needed DECIMAL(6,2) NOT NULL COMMENT 'mm per season',
    yield_per_acre_kg   DECIMAL(10,2) NOT NULL,
    UNIQUE KEY uq_crop_season_soil (crop_name, season, soil_type)
) ENGINE=InnoDB;

INSERT IGNORE INTO crop_yield (crop_name, season, soil_type, avg_rainfall_needed, yield_per_acre_kg) VALUES
('Paddy',     'kharif', 'alluvial', 1200, 2700),
('Paddy',     'kharif', 'clay',     1200, 2970),
('Paddy',     'kharif', 'loamy',    1150, 2835),
('Paddy',     'rabi',   'alluvial', 900,  2565),
('Wheat',     'rabi',   'alluvial', 450,  1800),
('Wheat',     'rabi',   'loamy',    450,  1890),
('Maize',     'kharif', 'loamy',    600,  2200),
('Maize',     'rabi',   'alluvial', 500,  2100),
('Cotton',    'kharif', 'clay',     700,  600),
('Cotton',    'kharif', 'sandy',    650,  520),
('Groundnut', 'kharif', 'sandy',    550,  900),
('Groundnut', 'rabi',   'sandy',    450,  850),
('Sugarcane', 'kharif', 'alluvial', 1800, 40000),
('Soybean',   'kharif', 'loamy',    650,  1200),
('Jowar',     'kharif', 'sandy',    450,  1400),
('Jowar',     'rabi',   'loamy',    350,  1250);

CREATE TABLE IF NOT EXISTS otp_verifications (
    otp_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone_number    VARCHAR(15) NOT NULL,
    otp_code        VARCHAR(6) NOT NULL,
    purpose         ENUM('LOGIN','RESET_PASSWORD','CHANGE_PHONE','REGISTER_VERIFY') NOT NULL,
    verified        BOOLEAN DEFAULT FALSE,
    expires_at      TIMESTAMP NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_otp_phone (phone_number),
    INDEX idx_otp_purpose (purpose)
) ENGINE=InnoDB;

SELECT 'Migration complete.' AS status;
