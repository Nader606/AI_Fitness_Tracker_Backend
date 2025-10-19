-- Create exercises table
CREATE TABLE IF NOT EXISTS exercises (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           name VARCHAR(255) NOT NULL,
                           description TEXT,
                           instructions JSONB,
                           muscle_groups JSONB,
                           equipment JSONB,
                           difficulty VARCHAR(50) CHECK (difficulty IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
                           category VARCHAR(100),
                           image_url VARCHAR(500),
                           video_url VARCHAR(500),
                           tips JSONB,
                           variations JSONB,
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           deleted_at TIMESTAMP,
                           isFavorite BOOLEAN DEFAULT FALSE
);

-- Create indexes for better search performance
CREATE INDEX IF NOT EXISTS idx_exercises_muscle_groups ON exercises USING GIN (muscle_groups);
CREATE INDEX IF NOT EXISTS idx_exercises_equipment ON exercises USING GIN (equipment);
CREATE INDEX IF NOT EXISTS idx_exercises_difficulty ON exercises (difficulty);
CREATE INDEX IF NOT EXISTS idx_exercises_category ON exercises (category);
CREATE INDEX IF NOT EXISTS idx_exercises_name ON exercises (name);
CREATE INDEX IF NOT EXISTS idx_exercises_deleted_at ON exercises (deleted_at);