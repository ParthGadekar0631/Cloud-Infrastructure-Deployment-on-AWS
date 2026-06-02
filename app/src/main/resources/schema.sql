CREATE TABLE IF NOT EXISTS deployment_tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    environment VARCHAR(30) NOT NULL CHECK (environment IN ('dev', 'staging', 'production')),
    status VARCHAR(40) NOT NULL CHECK (status IN ('pending', 'in_progress', 'deployed', 'failed', 'rollback_required')),
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('low', 'medium', 'high', 'critical')),
    owner VARCHAR(80) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_deployment_tasks_status ON deployment_tasks(status);
CREATE INDEX IF NOT EXISTS idx_deployment_tasks_environment ON deployment_tasks(environment);
CREATE INDEX IF NOT EXISTS idx_deployment_tasks_priority ON deployment_tasks(priority);
