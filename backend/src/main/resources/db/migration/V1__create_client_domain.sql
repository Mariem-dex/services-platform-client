CREATE TABLE user_account (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) UNIQUE,
    phone VARCHAR(32) UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(24) NOT NULL,
    account_status VARCHAR(24) NOT NULL,
    token_version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE client_profile (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE,
    address VARCHAR(255),
    preferred_language VARCHAR(8) NOT NULL DEFAULT 'fr',
    theme VARCHAR(16) NOT NULL DEFAULT 'system',
    appointment_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_client_user FOREIGN KEY (user_id) REFERENCES user_account(id)
);

CREATE TABLE provider_profile (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE,
    domain VARCHAR(120) NOT NULL,
    zone VARCHAR(160) NOT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    CONSTRAINT fk_provider_user FOREIGN KEY (user_id) REFERENCES user_account(id)
);

CREATE TABLE service_category (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE service_offering (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    provider_id VARCHAR(36) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    category_id VARCHAR(36) NOT NULL,
    zone VARCHAR(160) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_service_provider FOREIGN KEY (provider_id) REFERENCES provider_profile(id),
    CONSTRAINT fk_service_category FOREIGN KEY (category_id) REFERENCES service_category(id)
);

CREATE TABLE provider_availability (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    provider_id VARCHAR(36) NOT NULL,
    starts_at TIMESTAMP NOT NULL,
    ends_at TIMESTAMP NOT NULL,
    CONSTRAINT ck_availability_interval CHECK (ends_at > starts_at),
    CONSTRAINT fk_availability_provider FOREIGN KEY (provider_id) REFERENCES provider_profile(id)
);

CREATE TABLE appointment (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    client_id VARCHAR(36) NOT NULL,
    provider_id VARCHAR(36) NOT NULL,
    service_id VARCHAR(36) NOT NULL,
    scheduled_at TIMESTAMP NOT NULL,
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_client FOREIGN KEY (client_id) REFERENCES client_profile(id),
    CONSTRAINT fk_appointment_provider FOREIGN KEY (provider_id) REFERENCES provider_profile(id),
    CONSTRAINT fk_appointment_service FOREIGN KEY (service_id) REFERENCES service_offering(id)
);

CREATE TABLE review (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    appointment_id VARCHAR(36) NOT NULL UNIQUE,
    client_id VARCHAR(36) NOT NULL,
    provider_id VARCHAR(36) NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_review_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_review_appointment FOREIGN KEY (appointment_id) REFERENCES appointment(id),
    CONSTRAINT fk_review_client FOREIGN KEY (client_id) REFERENCES client_profile(id),
    CONSTRAINT fk_review_provider FOREIGN KEY (provider_id) REFERENCES provider_profile(id)
);

CREATE TABLE notification (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    appointment_id VARCHAR(36),
    type VARCHAR(40) NOT NULL,
    message VARCHAR(500) NOT NULL,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES user_account(id),
    CONSTRAINT fk_notification_appointment FOREIGN KEY (appointment_id) REFERENCES appointment(id)
);

CREATE TABLE moderation_incident (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    source VARCHAR(24) NOT NULL,
    content_type VARCHAR(32) NOT NULL,
    target_type VARCHAR(32),
    target_id VARCHAR(36),
    matched_term VARCHAR(100),
    details VARCHAR(1000),
    severity VARCHAR(16),
    status VARCHAR(24) NOT NULL,
    decision_reason VARCHAR(500),
    decided_by_user_id VARCHAR(36),
    decided_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_incident_user FOREIGN KEY (user_id) REFERENCES user_account(id),
    CONSTRAINT fk_incident_decider FOREIGN KEY (decided_by_user_id) REFERENCES user_account(id)
);

CREATE TABLE moderation_appeal (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    incident_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING_REVIEW',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appeal_incident FOREIGN KEY (incident_id) REFERENCES moderation_incident(id),
    CONSTRAINT fk_appeal_user FOREIGN KEY (user_id) REFERENCES user_account(id)
);

CREATE TABLE password_reset_token (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reset_token_user FOREIGN KEY (user_id) REFERENCES user_account(id)
);

CREATE TABLE chatbot_config (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    locale VARCHAR(8) NOT NULL
);

CREATE TABLE conversation (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    client_id VARCHAR(36),
    chatbot_id VARCHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_conversation_client FOREIGN KEY (client_id) REFERENCES client_profile(id),
    CONSTRAINT fk_conversation_chatbot FOREIGN KEY (chatbot_id) REFERENCES chatbot_config(id)
);

CREATE INDEX idx_service_category_zone ON service_offering(category_id, zone);
CREATE INDEX idx_availability_provider_period ON provider_availability(provider_id, starts_at, ends_at);
CREATE INDEX idx_appointment_client_schedule ON appointment(client_id, scheduled_at);
CREATE INDEX idx_notification_user_created ON notification(user_id, created_at);
