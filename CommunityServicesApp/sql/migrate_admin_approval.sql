USE community_app;

ALTER TABLE users
    ADD COLUMN is_approved BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE service_requests
    ADD COLUMN assigned_worker_id INT NULL,
    ADD CONSTRAINT fk_service_request_worker
        FOREIGN KEY (assigned_worker_id) REFERENCES users(id) ON DELETE SET NULL;

CREATE TABLE IF NOT EXISTS volunteer_initiatives (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    location VARCHAR(150) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    capacity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS volunteer_participants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    initiative_id INT NOT NULL,
    signed_up_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, initiative_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (initiative_id) REFERENCES volunteer_initiatives(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transportation_routes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    route_name VARCHAR(100) NOT NULL,
    route_type VARCHAR(30) NOT NULL,
    stops TEXT NOT NULL,
    schedule TEXT NOT NULL,
    service_status VARCHAR(30) NOT NULL DEFAULT 'On Schedule'
);

CREATE TABLE IF NOT EXISTS emergency_alerts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    alert_type VARCHAR(30) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    detected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS emergency_alert_reads (
    alert_id INT NOT NULL,
    user_id INT NOT NULL,
    read_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (alert_id, user_id),
    FOREIGN KEY (alert_id) REFERENCES emergency_alerts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS flagged_content (
    id INT AUTO_INCREMENT PRIMARY KEY,
    content_type VARCHAR(30) NOT NULL,
    content_id INT NOT NULL,
    reason VARCHAR(150) NOT NULL,
    summary TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    flagged_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL
);
