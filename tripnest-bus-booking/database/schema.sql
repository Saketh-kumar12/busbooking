-- ==========================================================
-- TRIPNEST BUS BOOKING SYSTEM
-- PHASE 2 DATABASE SCHEMA
-- MySQL 8+
-- ==========================================================

CREATE DATABASE IF NOT EXISTS tripnest_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tripnest_db;


-- ==========================================================
-- ROLES
-- ==========================================================

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_roles_name
        UNIQUE (name)
) ENGINE=InnoDB;


-- ==========================================================
-- USERS
-- ==========================================================

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,

    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,

    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,

    password VARCHAR(255) NOT NULL,

    gender VARCHAR(20),
    date_of_birth DATE,
    profile_image VARCHAR(500),

    enabled BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_users_email
        UNIQUE (email),

    CONSTRAINT uk_users_phone
        UNIQUE (phone),

    INDEX idx_users_email (email),
    INDEX idx_users_phone (phone),
    INDEX idx_users_enabled (enabled)
) ENGINE=InnoDB;


-- ==========================================================
-- USER ROLES
-- ==========================================================

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON DELETE CASCADE,

    INDEX idx_user_roles_user (user_id),
    INDEX idx_user_roles_role (role_id)
) ENGINE=InnoDB;


-- ==========================================================
-- BUSES
-- ==========================================================

CREATE TABLE IF NOT EXISTS buses (
    id BIGINT NOT NULL AUTO_INCREMENT,

    bus_number VARCHAR(30) NOT NULL,
    bus_name VARCHAR(100) NOT NULL,
    operator_name VARCHAR(100) NOT NULL,

    bus_type VARCHAR(30) NOT NULL,

    total_seats INT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    amenities TEXT,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_buses_bus_number
        UNIQUE (bus_number),

    INDEX idx_buses_operator (operator_name),
    INDEX idx_buses_status (status),
    INDEX idx_buses_type (bus_type)
) ENGINE=InnoDB;


-- ==========================================================
-- CITIES
-- ==========================================================

CREATE TABLE IF NOT EXISTS cities (
    id BIGINT NOT NULL AUTO_INCREMENT,

    name VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_cities_name_state
        UNIQUE (name, state),

    INDEX idx_cities_name (name),
    INDEX idx_cities_active (active)
) ENGINE=InnoDB;


-- ==========================================================
-- ROUTES
-- ==========================================================

CREATE TABLE IF NOT EXISTS routes (
    id BIGINT NOT NULL AUTO_INCREMENT,

    source_city_id BIGINT NOT NULL,
    destination_city_id BIGINT NOT NULL,

    distance DECIMAL(10,2) NOT NULL,
    estimated_duration VARCHAR(30) NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_routes_source_destination
        UNIQUE (source_city_id, destination_city_id),

    CONSTRAINT fk_routes_source_city
        FOREIGN KEY (source_city_id)
        REFERENCES cities(id),

    CONSTRAINT fk_routes_destination_city
        FOREIGN KEY (destination_city_id)
        REFERENCES cities(id),

    INDEX idx_routes_source (source_city_id),
    INDEX idx_routes_destination (destination_city_id),
    INDEX idx_routes_active (active)
) ENGINE=InnoDB;


-- ==========================================================
-- SEATS
-- ==========================================================

CREATE TABLE IF NOT EXISTS seats (
    id BIGINT NOT NULL AUTO_INCREMENT,

    bus_id BIGINT NOT NULL,

    seat_number VARCHAR(20) NOT NULL,
    seat_row INT NOT NULL,
    seat_column INT NOT NULL,

    seat_type VARCHAR(20) NOT NULL,
    position VARCHAR(20) NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_seats_bus_seat_number
        UNIQUE (bus_id, seat_number),

    CONSTRAINT fk_seats_bus
        FOREIGN KEY (bus_id)
        REFERENCES buses(id)
        ON DELETE CASCADE,

    INDEX idx_seats_bus (bus_id),
    INDEX idx_seats_bus_type (bus_id, seat_type)
) ENGINE=InnoDB;


-- ==========================================================
-- SCHEDULES
-- ==========================================================

CREATE TABLE IF NOT EXISTS schedules (
    id BIGINT NOT NULL AUTO_INCREMENT,

    bus_id BIGINT NOT NULL,
    route_id BIGINT NOT NULL,

    departure_date DATE NOT NULL,
    departure_time TIME NOT NULL,

    arrival_date DATE NOT NULL,
    arrival_time TIME NOT NULL,

    fare DECIMAL(12,2) NOT NULL,

    available_seats INT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_schedules_bus_departure
        UNIQUE (
            bus_id,
            departure_date,
            departure_time
        ),

    CONSTRAINT fk_schedules_bus
        FOREIGN KEY (bus_id)
        REFERENCES buses(id),

    CONSTRAINT fk_schedules_route
        FOREIGN KEY (route_id)
        REFERENCES routes(id),

    INDEX idx_schedules_route_date
        (route_id, departure_date),

    INDEX idx_schedules_bus_date
        (bus_id, departure_date),

    INDEX idx_schedules_status
        (status)
) ENGINE=InnoDB;


-- ==========================================================
-- BOOKINGS
-- ==========================================================

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,

    booking_code VARCHAR(20) NOT NULL,

    user_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,

    passenger_count INT NOT NULL,

    base_fare DECIMAL(12,2) NOT NULL,
    convenience_fee DECIMAL(12,2) NOT NULL,
    discount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    booked_at DATETIME(6),

    cancelled_at DATETIME(6),
    cancellation_reason VARCHAR(500),

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_bookings_booking_code
        UNIQUE (booking_code),

    CONSTRAINT fk_bookings_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_bookings_schedule
        FOREIGN KEY (schedule_id)
        REFERENCES schedules(id),

    INDEX idx_bookings_user (user_id),
    INDEX idx_bookings_schedule (schedule_id),
    INDEX idx_bookings_status (status),
    INDEX idx_bookings_created_at (created_at)
) ENGINE=InnoDB;


-- ==========================================================
-- BOOKING SEATS
-- ==========================================================

CREATE TABLE IF NOT EXISTS booking_seats (
    id BIGINT NOT NULL AUTO_INCREMENT,

    booking_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'LOCKED',

    locked_until DATETIME(6),

    fare DECIMAL(12,2) NOT NULL,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_booking_seats_schedule_seat
        UNIQUE (schedule_id, seat_id),

    CONSTRAINT fk_booking_seats_booking
        FOREIGN KEY (booking_id)
        REFERENCES bookings(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_booking_seats_schedule
        FOREIGN KEY (schedule_id)
        REFERENCES schedules(id),

    CONSTRAINT fk_booking_seats_seat
        FOREIGN KEY (seat_id)
        REFERENCES seats(id),

    INDEX idx_booking_seats_booking (booking_id),
    INDEX idx_booking_seats_schedule (schedule_id),
    INDEX idx_booking_seats_status (status),
    INDEX idx_booking_seats_lock (locked_until)
) ENGINE=InnoDB;


-- ==========================================================
-- PASSENGERS
-- ==========================================================

CREATE TABLE IF NOT EXISTS passengers (
    id BIGINT NOT NULL AUTO_INCREMENT,

    booking_id BIGINT NOT NULL,
    booking_seat_id BIGINT NOT NULL,

    full_name VARCHAR(120) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) NOT NULL,

    mobile_number VARCHAR(20) NOT NULL,
    email VARCHAR(100),

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_passengers_booking_seat
        UNIQUE (booking_seat_id),

    CONSTRAINT fk_passengers_booking
        FOREIGN KEY (booking_id)
        REFERENCES bookings(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_passengers_booking_seat
        FOREIGN KEY (booking_seat_id)
        REFERENCES booking_seats(id),

    INDEX idx_passengers_booking (booking_id),
    INDEX idx_passengers_name (full_name)
) ENGINE=InnoDB;


-- ==========================================================
-- PAYMENTS
-- ==========================================================

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT,

    booking_id BIGINT NOT NULL,

    transaction_id VARCHAR(100),
    gateway_order_id VARCHAR(100) UNIQUE,
    gateway_method VARCHAR(40),
    payment_id VARCHAR(50) NOT NULL,

    amount DECIMAL(12,2) NOT NULL,

    payment_method VARCHAR(30) NOT NULL,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    paid_at DATETIME(6),

    failure_reason VARCHAR(500),
    refund_amount DECIMAL(12,2),
    refunded_at DATETIME(6),

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_payments_booking
        UNIQUE (booking_id),

    CONSTRAINT uk_payments_transaction_id
        UNIQUE (transaction_id),

    CONSTRAINT uk_payments_payment_id
        UNIQUE (payment_id),

    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id)
        REFERENCES bookings(id)
        ON DELETE CASCADE,

    INDEX idx_payments_status (payment_status),
    INDEX idx_payments_method (payment_method),
    INDEX idx_payments_created_at (created_at)
) ENGINE=InnoDB;


-- ==========================================================
-- OFFERS
-- ==========================================================

CREATE TABLE IF NOT EXISTS offers (
    id BIGINT NOT NULL AUTO_INCREMENT,

    code VARCHAR(30) NOT NULL,

    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),

    discount_type VARCHAR(20) NOT NULL,

    discount_value DECIMAL(12,2) NOT NULL,
    minimum_amount DECIMAL(12,2) NOT NULL,
    maximum_discount DECIMAL(12,2),

    valid_from DATETIME(6) NOT NULL,
    valid_to DATETIME(6) NOT NULL,

    usage_limit INT,
    usage_count INT NOT NULL DEFAULT 0,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_offers_code
        UNIQUE (code),

    INDEX idx_offers_active (active),
    INDEX idx_offers_validity (valid_from, valid_to)
) ENGINE=InnoDB;


-- ==========================================================
-- INITIAL ROLES
-- ==========================================================

INSERT INTO roles (
    name,
    created_at,
    updated_at,
    version
)
SELECT
    'ROLE_USER',
    NOW(6),
    NOW(6),
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM roles
    WHERE name = 'ROLE_USER'
);

INSERT INTO roles (
    name,
    created_at,
    updated_at,
    version
)
SELECT
    'ROLE_ADMIN',
    NOW(6),
    NOW(6),
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM roles
    WHERE name = 'ROLE_ADMIN'
);