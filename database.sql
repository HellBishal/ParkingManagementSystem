CREATE DATABASE parking_db;
USE parking_db;

CREATE TABLE admin (
                       admin_id INT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password VARCHAR(100) NOT NULL
);

CREATE TABLE slots (
                       slot_id INT AUTO_INCREMENT PRIMARY KEY,
                       slot_number VARCHAR(10) NOT NULL UNIQUE,
                       vehicle_type ENUM('Car','Bike') NOT NULL,
                       status ENUM('Free','Occupied') DEFAULT 'Free'
);

CREATE TABLE parking_records (
                                 record_id INT AUTO_INCREMENT PRIMARY KEY,
                                 vehicle_number VARCHAR(20) NOT NULL,
                                 vehicle_type ENUM('Car','Bike') NOT NULL,
                                 slot_id INT NOT NULL,
                                 entry_time DATETIME NOT NULL,
                                 exit_time DATETIME NULL,
                                 amount DECIMAL(8,2) DEFAULT 0,
                                 FOREIGN KEY (slot_id) REFERENCES slots(slot_id)
);

INSERT INTO admin (username, password) VALUES ('admin', 'admin123');

INSERT INTO slots (slot_number, vehicle_type) VALUES
                                                  ('C1','Car'), ('C2','Car'), ('C3','Car'),
                                                  ('B1','Bike'), ('B2','Bike'), ('B3','Bike');