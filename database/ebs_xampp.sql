CREATE DATABASE IF NOT EXISTS ebs;
USE ebs;

CREATE TABLE IF NOT EXISTS login (
    meter_no VARCHAR(20) NOT NULL,
    username VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(50) NOT NULL,
    user VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS customer (
    name VARCHAR(100) NOT NULL,
    meter_no VARCHAR(20) NOT NULL PRIMARY KEY,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS meter_info (
    meter_no VARCHAR(20) NOT NULL PRIMARY KEY,
    meter_location VARCHAR(50) NOT NULL,
    meter_type VARCHAR(50) NOT NULL,
    phase_code VARCHAR(10) NOT NULL,
    bill_type VARCHAR(50) NOT NULL,
    days VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS tax (
    cost_per_unit VARCHAR(20) NOT NULL,
    meter_rent VARCHAR(20) NOT NULL,
    service_charge VARCHAR(20) NOT NULL,
    service_tax VARCHAR(20) NOT NULL,
    swacch_bharat_cess VARCHAR(20) NOT NULL,
    fixed_tax VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS bill (
    meter_no VARCHAR(20) NOT NULL,
    month VARCHAR(20) NOT NULL,
    units VARCHAR(20) NOT NULL,
    totalbill VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (meter_no, month)
);

CREATE TABLE IF NOT EXISTS payment_settings (
    id INT NOT NULL PRIMARY KEY,
    upi_id VARCHAR(100) NOT NULL DEFAULT '',
    payee_name VARCHAR(100) NOT NULL DEFAULT '',
    note_prefix VARCHAR(100) NOT NULL DEFAULT 'Electricity Bill',
    merchant_code VARCHAR(30) NOT NULL DEFAULT ''
);

INSERT IGNORE INTO payment_settings (id, upi_id, payee_name, note_prefix, merchant_code)
VALUES (1, '', '', 'Electricity Bill', '');

DELETE FROM login WHERE username = 'admin' AND user = 'Admin';
INSERT INTO login (meter_no, username, name, password, user)
VALUES ('', 'admin', 'Admin', 'admin', 'Admin');

DELETE FROM tax;
INSERT INTO tax (
    cost_per_unit,
    meter_rent,
    service_charge,
    service_tax,
    swacch_bharat_cess,
    fixed_tax
) VALUES (
    '9',
    '47',
    '22',
    '57',
    '6',
    '18'
);
