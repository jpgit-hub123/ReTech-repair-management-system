CREATE DATABASE IF NOT EXISTS retech_db;

USE retech_db;

CREATE TABLE roles (
	role_id INT PRIMARY KEY AUTO_INCREMENT,
	role_name VARCHAR(30) NOT NULL UNIQUE,
	description VARCHAR(255)
);

CREATE TABLE users (
	user_id INT PRIMARY KEY AUTO_INCREMENT,
	role_id INT NOT NULL,
	full_name VARCHAR(100) NOT NULL,
	username VARCHAR(50) NOT NULL UNIQUE,
	email VARCHAR(100) NOT NULL UNIQUE,
	password_hash VARCHAR(255) NOT NULL,
	is_active BOOLEAN NOT NULL DEFAULT TRUE,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

CREATE TABLE customers (
	customer_id INT PRIMARY KEY AUTO_INCREMENT,
	full_name VARCHAR(100) NOT NULL,
	phone VARCHAR(20) NOT NULL,
	email VARCHAR(100) NULL UNIQUE,
	address VARCHAR(255) NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE repairs (
	repair_id INT PRIMARY KEY AUTO_INCREMENT,
	customer_id INT NOT NULL,
	technician_id INT NULL,
	device_type VARCHAR(50) NOT NULL,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(100) NULL,
    serial_number VARCHAR(100) NULL,
    reported_issue TEXT NOT NULL,
    diagnosis TEXT NULL,
    repair_status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
    received_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_date DATETIME NULL,
    accessories TEXT NULL,
    expected_completion_date DATE NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (technician_id) REFERENCES users(user_id)
);

create table spare_parts (
	part_id INT PRIMARY KEY AUTO_INCREMENT,
	part_name VARCHAR(100) NOT NULL,
	category VARCHAR(50) NOT NULL,
	brand VARCHAR(50) NULL,
	unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
	quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
	reorder_level INT NOT NULL DEFAULT 5 CHECK (reorder_level >= 0),
	description TEXT NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

create table repair_parts (
	repair_part_id INT PRIMARY KEY AUTO_INCREMENT,
	repair_id INT NOT NULL,
	part_id INT NOT NULL,
	quantity INT NOT NULL CHECK (quantity > 0),
	unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
	allocated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	FOREIGN KEY (repair_id) REFERENCES repairs(repair_id),
	FOREIGN KEY (part_id) REFERENCES spare_parts(part_id)
);

CREATE TABLE invoices (
    invoice_id INT PRIMARY KEY AUTO_INCREMENT,
    repair_id INT NOT NULL UNIQUE,
    service_charge DECIMAL(10,2) NOT NULL CHECK (service_charge >= 0),
    total_amount DECIMAL(10,2) NOT NULL CHECK (total_amount >= 0),
    invoice_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    labor_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    additional_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00,
	FOREIGN KEY (repair_id) REFERENCES repairs(repair_id)
);

CREATE TABLE payments (
	payment_id INT PRIMARY KEY AUTO_INCREMENT,
	invoice_id INT NOT NULL UNIQUE,
	payment_method VARCHAR(20) NOT NULL CHECK (payment_method IN ('CASH', 'CARD')),
	amount_paid DECIMAL(10,2) NOT NULL CHECK (amount_paid > 0),
	payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	received_by INT NOT NULL,
	FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id),
	FOREIGN KEY (received_by) REFERENCES users(user_id)
);

CREATE TABLE repair_status_history (
    history_id INT PRIMARY KEY AUTO_INCREMENT,
    repair_id INT NOT NULL,
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by INT NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarks TEXT,
	FOREIGN KEY (repair_id) REFERENCES repairs(repair_id),
   	FOREIGN KEY (changed_by) REFERENCES users(user_id)
);