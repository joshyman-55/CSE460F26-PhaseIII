CREATE DATABASE IF NOT EXISTS community_app;
USE community_app;

DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'RESIDENT'
);

CREATE TABLE events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    location VARCHAR(150) NOT NULL,
    event_date DATETIME NOT NULL,
    capacity INT NOT NULL
);

INSERT INTO users (name, email, password_hash, role) VALUES
('Sam Resident', 'sam@example.com', '5f2a9c1e7b3d4a6f8e0c2b1d9a7f6e5c:236c5d94b82aca9c6f4a144610e04648bc0f5ed1ce6c96f83275a63112d81db4', 'RESIDENT');

INSERT INTO events (title, description, location, event_date, capacity) VALUES
('Park Cleanup', 'Help clean up the community park', 'Central Park', '2027-12-05 09:00:00', 30),
('Holiday Food Drive', 'Collect and sort food donations', 'Community Center', '2027-12-12 10:00:00', 50),
('Town Hall Meeting', 'Monthly resident meeting', 'City Hall', '2027-12-18 18:00:00', 100);
