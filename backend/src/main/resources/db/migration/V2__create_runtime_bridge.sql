CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    display_name VARCHAR(255) NOT NULL,
    age VARCHAR(32) NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('active', 'inactive')),
    email VARCHAR(320) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE adapter_rules (
    id VARCHAR(36) PRIMARY KEY,
    legacy_endpoint VARCHAR(255) NOT NULL,
    current_endpoint VARCHAR(255) NOT NULL,
    rule_type VARCHAR(32) NOT NULL,
    source_field VARCHAR(128),
    target_field VARCHAR(128),
    rule_value VARCHAR(512),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE transformation_events (
    id VARCHAR(36) PRIMARY KEY,
    analysis_id VARCHAR(36) REFERENCES analyses(id),
    legacy_endpoint VARCHAR(255) NOT NULL,
    current_endpoint VARCHAR(255) NOT NULL,
    original_request_json TEXT NOT NULL,
    transformed_request_json TEXT,
    response_json TEXT,
    outcome VARCHAR(16) NOT NULL CHECK (outcome IN ('SUCCESS', 'REJECTED')),
    failure_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_adapter_rules_endpoint ON adapter_rules(legacy_endpoint, current_endpoint);
CREATE INDEX idx_transformation_events_created_at ON transformation_events(created_at);
CREATE INDEX idx_transformation_events_analysis_id ON transformation_events(analysis_id);