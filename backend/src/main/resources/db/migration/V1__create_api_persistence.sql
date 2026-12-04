CREATE TABLE api_projects (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE api_contracts (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) NOT NULL REFERENCES api_projects(id),
    version_name VARCHAR(255) NOT NULL,
    contract_type VARCHAR(16) NOT NULL CHECK (contract_type IN ('OLD', 'NEW')),
    openapi_content TEXT NOT NULL,
    format VARCHAR(8) NOT NULL CHECK (format IN ('YAML', 'JSON')),
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE analyses (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) NOT NULL REFERENCES api_projects(id),
    old_contract_id VARCHAR(36) NOT NULL REFERENCES api_contracts(id),
    new_contract_id VARCHAR(36) NOT NULL REFERENCES api_contracts(id),
    total_findings INTEGER NOT NULL,
    auto_fixable_count INTEGER NOT NULL,
    manual_review_count INTEGER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE breaking_changes (
    id VARCHAR(36) PRIMARY KEY,
    analysis_id VARCHAR(36) NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    severity VARCHAR(16) NOT NULL,
    change_type VARCHAR(128) NOT NULL,
    endpoint VARCHAR(1024),
    old_value TEXT,
    new_value TEXT,
    explanation TEXT,
    suggested_solution TEXT,
    confidence_score DOUBLE PRECISION NOT NULL,
    resolution_status VARCHAR(64) NOT NULL
);

CREATE TABLE adapter_artifacts (
    id VARCHAR(36) PRIMARY KEY,
    analysis_id VARCHAR(36) NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    java_source TEXT,
    json_mapping TEXT,
    wasm_template TEXT,
    build_instructions TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_api_contracts_project_id ON api_contracts(project_id);
CREATE INDEX idx_analyses_project_id ON analyses(project_id);
CREATE INDEX idx_breaking_changes_analysis_id ON breaking_changes(analysis_id);
CREATE INDEX idx_adapter_artifacts_analysis_id ON adapter_artifacts(analysis_id);
