-- Users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(120) NOT NULL,
    role VARCHAR(16) NOT NULL CHECK (role IN ('ROLE_FAN', 'ROLE_ADMIN')),
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

CREATE INDEX idx_users_email ON users(email);

-- Matches table
CREATE TABLE matches (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    team_a VARCHAR(80) NOT NULL,
    team_b VARCHAR(80) NOT NULL,
    status VARCHAR(24) NOT NULL CHECK (status IN ('LIVE', 'COMPLETED', 'SCHEDULED')),
    current_innings INT NOT NULL DEFAULT 1,
    next_seq INT NOT NULL DEFAULT 1,
    overs_limit INT NOT NULL DEFAULT 20,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

-- Balls table (deliveries)
CREATE TABLE balls (
    id BIGSERIAL PRIMARY KEY,
    match_id VARCHAR(64) NOT NULL REFERENCES matches(id),
    seq INT NOT NULL,
    innings INT NOT NULL,
    over_number INT NOT NULL,
    ball_in_over INT NOT NULL,
    batter VARCHAR(100) NOT NULL,
    bowler VARCHAR(100) NOT NULL,
    runs_off_bat INT NOT NULL,
    extras INT NOT NULL DEFAULT 0,
    extra_type VARCHAR(16),
    is_legal BOOLEAN NOT NULL,
    is_wicket BOOLEAN NOT NULL DEFAULT false,
    dismissal_type VARCHAR(32),
    commentary TEXT,
    created_at TIMESTAMPTZ DEFAULT now(),
    UNIQUE (match_id, seq)
);

CREATE INDEX idx_balls_match_seq ON balls(match_id, seq);
CREATE INDEX idx_balls_match_innings_over ON balls(match_id, innings, over_number);

-- Predictions table
CREATE TABLE predictions (
    id BIGSERIAL PRIMARY KEY,
    match_id VARCHAR(64) NOT NULL REFERENCES matches(id),
    user_id UUID NOT NULL REFERENCES users(id),
    innings INT NOT NULL,
    over_number INT NOT NULL,
    bucket VARCHAR(10) NOT NULL CHECK (bucket IN ('0-5', '6-10', '11+')),
    points_awarded INT,
    created_at TIMESTAMPTZ DEFAULT now(),
    UNIQUE (match_id, user_id, innings, over_number)
);

CREATE INDEX idx_predictions_match_leaderboard ON predictions(match_id, user_id);
CREATE INDEX idx_predictions_match_over ON predictions(match_id, innings, over_number);

-- Chat messages table
CREATE TABLE chat_messages (
    id BIGSERIAL PRIMARY KEY,
    match_id VARCHAR(64) NOT NULL REFERENCES matches(id),
    user_id UUID NOT NULL REFERENCES users(id),
    user_name VARCHAR(120) NOT NULL,
    text VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);

CREATE INDEX idx_chat_match_created ON chat_messages(match_id, created_at DESC);

-- Innings summary table (for G2)
CREATE TABLE innings_summaries (
    id BIGSERIAL PRIMARY KEY,
    match_id VARCHAR(64) NOT NULL REFERENCES matches(id),
    innings INT NOT NULL,
    summary_text TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now(),
    UNIQUE (match_id, innings)
);

-- Create admin user (default: admin@krikbuzz.com / admin123)
INSERT INTO users (email, password_hash, name, role) 
VALUES ('admin@krikbuzz.com', '$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy2QMOG', 'Admin User', 'ROLE_ADMIN')
ON CONFLICT (email) DO NOTHING;

-- Create demo match
INSERT INTO matches (id, title, team_a, team_b, status, current_innings, next_seq, overs_limit)
VALUES ('demo', 'Demo Match: Team A vs Team B', 'Team A', 'Team B', 'LIVE', 1, 1, 20)
ON CONFLICT (id) DO NOTHING;
