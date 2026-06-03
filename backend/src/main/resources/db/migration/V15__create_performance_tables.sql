CREATE TABLE evaluation_cycles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE employee_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cycle_id UUID NOT NULL REFERENCES evaluation_cycles(id),
    employee_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    weight INTEGER NOT NULL,
    objective TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE metric_key_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    metric_id UUID NOT NULL REFERENCES employee_metrics(id) ON DELETE CASCADE,
    description TEXT NOT NULL
);

CREATE TABLE performance_ratings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    metric_id UUID NOT NULL REFERENCES employee_metrics(id),
    employee_id UUID NOT NULL,
    score INTEGER,
    comment TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    rated_by_employee_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
