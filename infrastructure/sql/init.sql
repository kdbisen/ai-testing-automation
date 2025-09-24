-- IoT Platform Database Initialization Script

-- Create databases for different services
CREATE DATABASE iot_devices;
CREATE DATABASE iot_data;
CREATE DATABASE iot_users;
CREATE DATABASE iot_notifications;

-- Grant permissions to iot_user
GRANT ALL PRIVILEGES ON DATABASE iot_devices TO iot_user;
GRANT ALL PRIVILEGES ON DATABASE iot_data TO iot_user;
GRANT ALL PRIVILEGES ON DATABASE iot_users TO iot_user;
GRANT ALL PRIVILEGES ON DATABASE iot_notifications TO iot_user;

-- Connect to iot_devices database
\c iot_devices;

-- Create devices table
CREATE TABLE IF NOT EXISTS devices (
    id BIGSERIAL PRIMARY KEY,
    device_id VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    device_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OFFLINE',
    user_id VARCHAR(255) NOT NULL,
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    firmware_version VARCHAR(50),
    hardware_version VARCHAR(50),
    location VARCHAR(100),
    timezone VARCHAR(50),
    configuration TEXT,
    metadata TEXT,
    ip_address VARCHAR(100),
    mac_address VARCHAR(50),
    serial_number VARCHAR(50),
    last_heartbeat TIMESTAMP,
    last_data_received TIMESTAMP,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for devices table
CREATE INDEX IF NOT EXISTS idx_device_user_id ON devices(user_id);
CREATE INDEX IF NOT EXISTS idx_device_status ON devices(status);
CREATE INDEX IF NOT EXISTS idx_device_type ON devices(device_type);
CREATE INDEX IF NOT EXISTS idx_device_created_date ON devices(created_date);

-- Connect to iot_data database
\c iot_data;

-- Create device_data table
CREATE TABLE IF NOT EXISTS device_data (
    id BIGSERIAL PRIMARY KEY,
    device_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    sensor_type VARCHAR(255) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    value TEXT,
    unit VARCHAR(50),
    location VARCHAR(100),
    metadata TEXT,
    quality VARCHAR(100),
    data_type VARCHAR(50),
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for device_data table
CREATE INDEX IF NOT EXISTS idx_device_data_device_id ON device_data(device_id);
CREATE INDEX IF NOT EXISTS idx_device_data_timestamp ON device_data(timestamp);
CREATE INDEX IF NOT EXISTS idx_device_data_sensor_type ON device_data(sensor_type);
CREATE INDEX IF NOT EXISTS idx_device_data_user_id ON device_data(user_id);

-- Create data_alerts table
CREATE TABLE IF NOT EXISTS data_alerts (
    id BIGSERIAL PRIMARY KEY,
    device_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    alert_type VARCHAR(255) NOT NULL,
    severity VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    message VARCHAR(1000) NOT NULL,
    description TEXT,
    sensor_type VARCHAR(100),
    threshold VARCHAR(100),
    actual_value VARCHAR(100),
    location VARCHAR(100),
    timestamp TIMESTAMP NOT NULL,
    acknowledged_at TIMESTAMP,
    resolved_at TIMESTAMP,
    acknowledged_by VARCHAR(100),
    resolved_by VARCHAR(100),
    resolution_notes TEXT,
    metadata TEXT,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for data_alerts table
CREATE INDEX IF NOT EXISTS idx_data_alert_device_id ON data_alerts(device_id);
CREATE INDEX IF NOT EXISTS idx_data_alert_timestamp ON data_alerts(timestamp);
CREATE INDEX IF NOT EXISTS idx_data_alert_severity ON data_alerts(severity);
CREATE INDEX IF NOT EXISTS idx_data_alert_status ON data_alerts(status);
CREATE INDEX IF NOT EXISTS idx_data_alert_user_id ON data_alerts(user_id);

-- Connect to iot_users database
\c iot_users;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    last_login TIMESTAMP,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for users table
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);

-- Connect to iot_notifications database
\c iot_notifications;

-- Create notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    device_id VARCHAR(255),
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(50) NOT NULL DEFAULT 'UNREAD',
    read_at TIMESTAMP,
    sent_at TIMESTAMP,
    metadata TEXT,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for notifications table
CREATE INDEX IF NOT EXISTS idx_notifications_user_id ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_notifications_device_id ON notifications(device_id);
CREATE INDEX IF NOT EXISTS idx_notifications_status ON notifications(status);
CREATE INDEX IF NOT EXISTS idx_notifications_type ON notifications(type);
CREATE INDEX IF NOT EXISTS idx_notifications_created_date ON notifications(created_date);
