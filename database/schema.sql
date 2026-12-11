-- ============================================================
-- Farmer Support Application - MySQL Schema (no ORM, plain SQL)
-- ============================================================

CREATE DATABASE IF NOT EXISTS farmer_portal_v3_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE farmer_portal_v3_db;

CREATE TABLE farmers (
    farmer_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(150) NOT NULL,
    phone_number    VARCHAR(15)  NOT NULL UNIQUE,
    aadhaar_number  VARCHAR(20)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    village         VARCHAR(120),
    district        VARCHAR(120),
    state           VARCHAR(120),
    pincode         VARCHAR(10),
    latitude        DECIMAL(10,7),
    longitude       DECIMAL(10,7),
    preferred_lang  ENUM('en','hi','te') DEFAULT 'en',
    land_acreage    DECIMAL(8,2) DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_farmer_phone (phone_number),
    INDEX idx_farmer_location (latitude, longitude)
) ENGINE=InnoDB;

CREATE TABLE crop_data (
    crop_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id       BIGINT NOT NULL,
    crop_type       VARCHAR(80) DEFAULT 'Paddy',
    acreage         DECIMAL(8,2) NOT NULL,
    season          VARCHAR(40),
    expected_yield_kg DECIMAL(12,2),
    actual_yield_kg   DECIMAL(12,2),
    sowing_date     DATE,
    harvest_date    DATE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_crop_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    INDEX idx_crop_farmer (farmer_id)
) ENGINE=InnoDB;

CREATE TABLE transactions (
    transaction_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id        BIGINT NOT NULL,
    order_id         BIGINT,
    amount           DECIMAL(12,2) NOT NULL,
    payment_mode     ENUM('UPI','QR','CASH','BANK_TRANSFER') DEFAULT 'UPI',
    upi_ref_id       VARCHAR(100),
    status           ENUM('PENDING','SUCCESS','FAILED','REFUNDED') DEFAULT 'PENDING',
    receipt_number   VARCHAR(50) UNIQUE,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    INDEX idx_txn_farmer (farmer_id),
    INDEX idx_txn_status (status)
) ENGINE=InnoDB;

CREATE TABLE weather_alerts (
    alert_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    region          VARCHAR(120) NOT NULL,
    latitude        DECIMAL(10,7),
    longitude       DECIMAL(10,7),
    alert_type      ENUM('RAIN','STORM','DROUGHT','HEATWAVE','FROST','CYCLONE') NOT NULL,
    severity        ENUM('LOW','MEDIUM','HIGH','SEVERE') DEFAULT 'MEDIUM',
    message         VARCHAR(500) NOT NULL,
    valid_from      DATETIME,
    valid_until     DATETIME,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_alert_region (region),
    INDEX idx_alert_location (latitude, longitude)
) ENGINE=InnoDB;

CREATE TABLE disaster_reports (
    report_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id         BIGINT NOT NULL,
    disaster_type     ENUM('FLOOD','DROUGHT','PEST','FIRE','STORM','HAIL','TSUNAMI','OTHER') NOT NULL,
    crop_type         VARCHAR(80),
    acres_affected    DECIMAL(8,2),
    quantity_lost_kg  DECIMAL(12,2),
    description       TEXT,
    photo_url         VARCHAR(500),
    aadhaar_number    VARCHAR(20),
    phone_number      VARCHAR(15),
    latitude          DECIMAL(10,7) NOT NULL,
    longitude         DECIMAL(10,7) NOT NULL,
    status            ENUM('SUBMITTED','UNDER_REVIEW','VERIFIED','REJECTED','COMPENSATED') DEFAULT 'SUBMITTED',
    compensation_amount DECIMAL(12,2),
    reviewed_at       TIMESTAMP NULL,
    reported_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    INDEX idx_report_farmer (farmer_id),
    INDEX idx_report_status (status)
) ENGINE=InnoDB;

CREATE TABLE crop_yield (
    crop_id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    crop_name           VARCHAR(50) NOT NULL,
    season              ENUM('kharif','rabi') NOT NULL,
    soil_type           ENUM('alluvial','clay','loamy','sandy') NOT NULL,
    avg_rainfall_needed DECIMAL(6,2) NOT NULL COMMENT 'mm per season',
    yield_per_acre_kg   DECIMAL(10,2) NOT NULL,
    UNIQUE KEY uq_crop_season_soil (crop_name, season, soil_type)
) ENGINE=InnoDB;

-- Used for: forgot-password, OTP-based login, and changing phone number.
-- purpose distinguishes which flow the OTP was issued for so one can't be
-- reused for another (e.g. a registration OTP can't be used to reset a
-- password). In production, otp_code delivery goes through a real SMS
-- gateway (MSG91/Twilio); for now it's also written to the notifications
-- table so it's visible in-app for testing without a live SMS account.
CREATE TABLE otp_verifications (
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

CREATE TABLE govt_store (
    product_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name    VARCHAR(150) NOT NULL,
    category        ENUM('PESTICIDE','FERTILIZER','NUTRIENT','SEED','EQUIPMENT') NOT NULL,
    description     TEXT,
    unit            VARCHAR(30) DEFAULT 'kg',
    price_per_unit  DECIMAL(10,2) NOT NULL,
    stock_qty       INT DEFAULT 0,
    subsidized      BOOLEAN DEFAULT FALSE,
    subsidy_percent DECIMAL(5,2) DEFAULT 0,
    image_url       VARCHAR(500),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_store_category (category)
) ENGINE=InnoDB;

CREATE TABLE orders (
    order_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id       BIGINT NOT NULL,
    product_id      BIGINT NOT NULL,
    quantity        DECIMAL(10,2) NOT NULL,
    total_amount    DECIMAL(12,2) NOT NULL,
    delivery_address VARCHAR(300),
    status          ENUM('PLACED','CONFIRMED','SHIPPED','DELIVERED','CANCELLED') DEFAULT 'PLACED',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_farmer  FOREIGN KEY (farmer_id)  REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    CONSTRAINT fk_order_product FOREIGN KEY (product_id) REFERENCES govt_store(product_id),
    INDEX idx_order_farmer (farmer_id)
) ENGINE=InnoDB;

CREATE TABLE marketplace (
    listing_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id       BIGINT NOT NULL,
    crop_type       VARCHAR(80) DEFAULT 'Paddy',
    quantity_kg     DECIMAL(12,2) NOT NULL,
    expected_price  DECIMAL(10,2) NOT NULL,
    msp_price       DECIMAL(10,2),
    sale_type       ENUM('OPEN_MARKET','GOVT_MSP') DEFAULT 'OPEN_MARKET',
    buyer_id        BIGINT NULL,
    buyer_type      ENUM('FARMER','TRADER','GOVERNMENT') DEFAULT NULL,
    status          ENUM('LISTED','PENDING','SOLD','CANCELLED') DEFAULT 'LISTED',
    procurement_center VARCHAR(200),
    listed_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sold_at         TIMESTAMP NULL,
    CONSTRAINT fk_market_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    INDEX idx_market_status (status),
    INDEX idx_market_sale_type (sale_type)
) ENGINE=InnoDB;

CREATE TABLE forum_posts (
    post_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id       BIGINT NOT NULL,
    title           VARCHAR(200) NOT NULL,
    content         TEXT NOT NULL,
    category        VARCHAR(80) DEFAULT 'General',
    likes_count     INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_post_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    INDEX idx_post_farmer (farmer_id)
) ENGINE=InnoDB;

CREATE TABLE forum_replies (
    reply_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id         BIGINT NOT NULL,
    farmer_id       BIGINT NOT NULL,
    reply_text      TEXT NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reply_post   FOREIGN KEY (post_id)   REFERENCES forum_posts(post_id) ON DELETE CASCADE,
    CONSTRAINT fk_reply_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE,
    INDEX idx_reply_post (post_id)
) ENGINE=InnoDB;

CREATE TABLE notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id       BIGINT,
    channel         ENUM('SMS','PUSH','BOTH') DEFAULT 'BOTH',
    title           VARCHAR(150),
    message         VARCHAR(500) NOT NULL,
    status          ENUM('QUEUED','SENT','FAILED') DEFAULT 'QUEUED',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE govt_schemes (
    scheme_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    scheme_name     VARCHAR(200) NOT NULL,
    description     TEXT,
    eligibility     TEXT,
    subsidy_amount  DECIMAL(12,2),
    valid_until     DATE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT INTO govt_store (product_name, category, description, unit, price_per_unit, stock_qty, subsidized, subsidy_percent)
VALUES
('Urea Fertilizer', 'FERTILIZER', 'Nitrogen-rich fertilizer for paddy growth', 'kg', 6.50, 5000, TRUE, 50),
('DAP Fertilizer', 'FERTILIZER', 'Di-Ammonium Phosphate', 'kg', 27.00, 3000, TRUE, 40),
('Neem-based Pesticide', 'PESTICIDE', 'Organic pest control', 'litre', 220.00, 800, TRUE, 25),
('Paddy Seeds (BPT-5204)', 'SEED', 'High-yield paddy seed variety', 'kg', 55.00, 1200, TRUE, 30);

INSERT INTO crop_yield (crop_name, season, soil_type, avg_rainfall_needed, yield_per_acre_kg) VALUES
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
