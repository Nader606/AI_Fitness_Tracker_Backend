-- Workouts base tables and constraints

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- workouts
CREATE TABLE IF NOT EXISTS workouts (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id varchar(191) NOT NULL,
    title varchar(200) NOT NULL,
    notes varchar(2000),
    started_at timestamp with time zone NOT NULL,
    ended_at timestamp with time zone,
    template_id uuid,
    created_at timestamp with time zone NOT NULL,
    updated_at timestamp with time zone NOT NULL,
    deleted_at timestamp with time zone
);

CREATE INDEX IF NOT EXISTS idx_workouts_user_started ON workouts(user_id, started_at);
CREATE INDEX IF NOT EXISTS idx_workouts_user_id ON workouts(user_id);

-- workout_exercises
CREATE TABLE IF NOT EXISTS workout_exercises (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    workout_id uuid NOT NULL REFERENCES workouts(id) ON DELETE CASCADE,
    exercise_id varchar(191) NOT NULL,
    exercise_name varchar(200) NOT NULL,
    order_index int NOT NULL,
    notes varchar(1000),
    created_at timestamp with time zone NOT NULL,
    updated_at timestamp with time zone NOT NULL,
    deleted_at timestamp with time zone
);

CREATE INDEX IF NOT EXISTS idx_workout_exercises_workout ON workout_exercises(workout_id);

-- workout_sets
CREATE TABLE IF NOT EXISTS workout_sets (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    workout_exercise_id uuid NOT NULL REFERENCES workout_exercises(id) ON DELETE CASCADE,
    set_number int NOT NULL,
    reps int NOT NULL,
    weight_kg numeric(10,2) NOT NULL,
    rest_seconds int,
    rpe numeric(4,2),
    created_at timestamp with time zone NOT NULL,
    updated_at timestamp with time zone NOT NULL,
    deleted_at timestamp with time zone
);

CREATE INDEX IF NOT EXISTS idx_workout_sets_exercise ON workout_sets(workout_exercise_id);

-- user_progress
CREATE TABLE IF NOT EXISTS user_progress (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id varchar(191) NOT NULL,
    exercise_id varchar(191) NOT NULL,
    best_weight_kg numeric(10,2),
    best_reps int,
    one_rm_estimate numeric(10,2),
    recorded_at timestamp with time zone NOT NULL,
    workout_id uuid
);

CREATE INDEX IF NOT EXISTS idx_user_progress_user_ex ON user_progress(user_id, exercise_id, recorded_at);

-- workout_templates
CREATE TABLE IF NOT EXISTS workout_templates (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id varchar(191) NOT NULL,
    name varchar(200) NOT NULL,
    description varchar(1000),
    exercises_json jsonb NOT NULL,
    created_at timestamp with time zone NOT NULL,
    updated_at timestamp with time zone NOT NULL,
    deleted_at timestamp with time zone
);

CREATE INDEX IF NOT EXISTS idx_workout_templates_user ON workout_templates(user_id);


