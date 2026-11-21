CREATE DATABASE IF NOT EXISTS community_app;
USE community_app;

DROP TABLE IF EXISTS registrations;
DROP TABLE IF EXISTS service_requests;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'RESIDENT',
    department VARCHAR(50)
);

CREATE TABLE events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    location VARCHAR(150) NOT NULL,
    event_date DATETIME NOT NULL,
    capacity INT NOT NULL,
    category VARCHAR(30) NOT NULL DEFAULT 'Social',
    is_free BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    event_id INT NOT NULL,
    registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, event_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
);

CREATE TABLE service_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    location VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    department VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO users (name, email, password_hash, role, department) VALUES
    ('Sam Resident', 'sam@example.com', '5f2a9c1e7b3d4a6f8e0c2b1d9a7f6e5c:236c5d94b82aca9c6f4a144610e04648bc0f5ed1ce6c96f83275a63112d81db4', 'RESIDENT', NULL),
    ('City Admin', 'admin@example.com', 'ffbb9e5d32e4925c09f4e9965bc654b0:93d0c0aa88113cff3f139c4ea47c3f5c82e12cc040be057e58c78d0675ad9436', 'ADMIN', NULL),
    ('Pat Works', 'works@example.com', 'f090ab05be8904d0e57abdadcd6eb09a:fc46508cf289ab993f5a3a06976f38eef8f6ace3fa99e095aeffc0a36ca70a63', 'MANAGER', 'Public Works'),
    ('Uma Utilities', 'utilities@example.com', 'f090ab05be8904d0e57abdadcd6eb09a:fc46508cf289ab993f5a3a06976f38eef8f6ace3fa99e095aeffc0a36ca70a63', 'MANAGER', 'Utilities'),
    ('Parker Parks', 'parks@example.com', 'f090ab05be8904d0e57abdadcd6eb09a:fc46508cf289ab993f5a3a06976f38eef8f6ace3fa99e095aeffc0a36ca70a63', 'MANAGER', 'Parks');

INSERT INTO events (title, description, location, event_date, capacity, category, is_free) VALUES
    ('Park Cleanup', 'Help clean up the community park', 'Central Park', '2027-12-05 09:00:00', 30, 'Social', TRUE),
    ('Holiday Food Drive', 'Collect and sort food donations', 'Community Center', '2027-12-12 10:00:00', 50, 'Social', TRUE),
    ('Town Hall Meeting', 'Monthly resident meeting', 'City Hall', '2027-12-18 18:00:00', 100, 'Career', TRUE),
    ('Tree Planting Day', 'Plant trees along Main Street (small group)', 'Main Street', '2027-12-20 08:00:00', 2, 'Social', TRUE),
    ('Jazz in the Park', 'Live jazz night with food trucks', 'Central Park', '2027-12-08 19:00:00', 200, 'Music', FALSE),
    ('Coding Workshop', 'Intro to web development for beginners', 'Public Library', '2027-12-10 14:00:00', 25, 'Tech', TRUE),
    ('5K Fun Run', 'Community 5K race with medals', 'Riverside Trail', '2027-12-14 07:00:00', 150, 'Sports', FALSE),
    ('Job Fair', 'Meet local employers hiring now', 'Community Center', '2027-12-16 10:00:00', 120, 'Career', TRUE);

INSERT INTO service_requests (user_id, category, location, description, status, department) VALUES
    (1, 'Pothole', '51st Ave & Glendale Ave', 'Large pothole in the right lane', 'IN_PROGRESS', 'Public Works');