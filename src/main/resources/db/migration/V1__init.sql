CREATE TABLE bee_races (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    t01_crit_heat DOUBLE PRECISION NOT NULL,
    t02_warn_stress_heat DOUBLE PRECISION NOT NULL,
    t03_adult_norm_max DOUBLE PRECISION NOT NULL,
    t04_brood_warn_max DOUBLE PRECISION NOT NULL,
    t05_brood_ideal_max DOUBLE PRECISION NOT NULL,
    t06_brood_ideal_min DOUBLE PRECISION NOT NULL,
    t07_brood_warn_min DOUBLE PRECISION NOT NULL,
    t08_adult_norm_min DOUBLE PRECISION NOT NULL,
    t09_warn_stress_cold DOUBLE PRECISION NOT NULL,
    t10_crit_cold DOUBLE PRECISION NOT NULL,
    h01_crit_winter DOUBLE PRECISION NOT NULL,
    h02_warn_winter DOUBLE PRECISION NOT NULL,
    h03_crit_egg_dry DOUBLE PRECISION NOT NULL,
    h04_warn_egg_max DOUBLE PRECISION NOT NULL,
    h05_adult_norm_min DOUBLE PRECISION NOT NULL,
    h06_adult_norm_max DOUBLE PRECISION NOT NULL,
    h07_hatch_ideal_min DOUBLE PRECISION NOT NULL,
    h08_hatch_ideal_max DOUBLE PRECISION NOT NULL,
    h09_adult_ideal_min DOUBLE PRECISION NOT NULL,
    h10_adult_ideal_max DOUBLE PRECISION NOT NULL,
    h11_warn_fungus DOUBLE PRECISION NOT NULL,
    h12_crit_fungus DOUBLE PRECISION NOT NULL
);

CREATE TABLE devices (
    id BIGSERIAL PRIMARY KEY,
    external_code VARCHAR(50) NOT NULL UNIQUE,
    device_type VARCHAR(20) NOT NULL CHECK (device_type IN ('HIVE', 'OUTDOOR')),
    device_number INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    location_desc VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_devices_type_number UNIQUE (device_type, device_number)
);

CREATE TABLE hives (
    device_id BIGINT PRIMARY KEY REFERENCES devices(id) ON DELETE CASCADE,
    hive_number INTEGER NOT NULL UNIQUE,
    race_id BIGINT REFERENCES bee_races(id),
    notes VARCHAR(500)
);

CREATE TABLE hive_microclimate_readings (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    uptime_s BIGINT,
    temp_c DOUBLE PRECISION,
    humidity_pct DOUBLE PRECISION,
    pressure_hpa DOUBLE PRECISION,
    status_temp VARCHAR(100) NOT NULL,
    status_humidity VARCHAR(100) NOT NULL,
    status_pressure VARCHAR(100) NOT NULL,
    status_overall VARCHAR(100) NOT NULL,
    season VARCHAR(10) NOT NULL CHECK (season IN ('ZIMA', 'LATO'))
);

CREATE INDEX idx_hive_microclimate_device_time
    ON hive_microclimate_readings (device_id, recorded_at DESC);

CREATE TABLE hive_audio_analyses (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    wav_file_path VARCHAR(255) NOT NULL,
    e_ventilation DOUBLE PRECISION NOT NULL,
    e_drone DOUBLE PRECISION NOT NULL,
    e_queen DOUBLE PRECISION NOT NULL,
    e_hiss DOUBLE PRECISION NOT NULL,
    peak_freq_hz DOUBLE PRECISION NOT NULL,
    conclusion VARCHAR(100) NOT NULL,
    alert_code VARCHAR(20) NOT NULL,
    season VARCHAR(10) NOT NULL CHECK (season IN ('ZIMA', 'LATO'))
);

CREATE INDEX idx_hive_audio_device_time
    ON hive_audio_analyses (device_id, recorded_at DESC);

CREATE TABLE outdoor_readings (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    uptime_s BIGINT,
    temp_c DOUBLE PRECISION,
    humidity_pct DOUBLE PRECISION,
    pressure_hpa DOUBLE PRECISION,
    pm25 DOUBLE PRECISION,
    pm10 DOUBLE PRECISION,
    status_weather VARCHAR(100) NOT NULL,
    status_air VARCHAR(100) NOT NULL,
    season VARCHAR(10) NOT NULL CHECK (season IN ('ZIMA', 'LATO'))
);

CREATE INDEX idx_outdoor_readings_device_time
    ON outdoor_readings (device_id, recorded_at DESC);

CREATE TABLE alerts (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    source VARCHAR(20) NOT NULL CHECK (source IN ('MICROCLIMATE', 'AUDIO', 'OUTDOOR')),
    severity VARCHAR(20) NOT NULL CHECK (severity IN ('WARN', 'CRITICAL')),
    code VARCHAR(100) NOT NULL,
    message VARCHAR(500) NOT NULL,
    triggered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    acknowledged_at TIMESTAMPTZ
);

CREATE INDEX idx_alerts_device_time
    ON alerts (device_id, triggered_at DESC);

CREATE INDEX idx_alerts_unacknowledged
    ON alerts (triggered_at DESC)
    WHERE acknowledged_at IS NULL;

CREATE TABLE device_events (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    event_type VARCHAR(50) NOT NULL,
    description VARCHAR(500) NOT NULL
);

CREATE INDEX idx_device_events_device_time
    ON device_events (device_id, recorded_at DESC);

CREATE TABLE device_commands (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    command VARCHAR(255) NOT NULL,
    executed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    executed_at TIMESTAMPTZ
);

CREATE INDEX idx_device_commands_pending
    ON device_commands (device_id, created_at ASC)
    WHERE executed = FALSE;

CREATE VIEW v_hive_hourly_summary AS
SELECT
    h.hive_number,
    r.device_id,
    date_trunc('hour', r.recorded_at) AS hour_bucket,
    COUNT(*) AS samples_count,
    ROUND(AVG(r.temp_c)::numeric, 2) AS avg_temp_c,
    ROUND(MIN(r.temp_c)::numeric, 2) AS min_temp_c,
    ROUND(MAX(r.temp_c)::numeric, 2) AS max_temp_c,
    ROUND(AVG(r.humidity_pct)::numeric, 2) AS avg_humidity_pct,
    ROUND(AVG(r.pressure_hpa)::numeric, 2) AS avg_pressure_hpa,
    BOOL_OR(r.status_overall = 'ZAGROZENIE ZYCIA') AS has_critical,
    BOOL_OR(r.status_overall = 'WYMAGANA INTERWENCJA') AS has_warning
FROM hive_microclimate_readings r
JOIN hives h ON h.device_id = r.device_id
GROUP BY h.hive_number, r.device_id, date_trunc('hour', r.recorded_at);

INSERT INTO bee_races (
    name,
    t01_crit_heat, t02_warn_stress_heat, t03_adult_norm_max, t04_brood_warn_max,
    t05_brood_ideal_max, t06_brood_ideal_min, t07_brood_warn_min, t08_adult_norm_min,
    t09_warn_stress_cold, t10_crit_cold,
    h01_crit_winter, h02_warn_winter, h03_crit_egg_dry, h04_warn_egg_max,
    h05_adult_norm_min, h06_adult_norm_max, h07_hatch_ideal_min, h08_hatch_ideal_max,
    h09_adult_ideal_min, h10_adult_ideal_max, h11_warn_fungus, h12_crit_fungus
) VALUES
    ('A. m. jemenitica', 61.0, 45.0, 45.0, 36.0, 36.0, 34.0, 34.0, 20.0, 20.0,  0.0, 10.0, 40.0, 40.0, 50.0, 50.0, 100.0, 90.0, 95.0, 40.0, 70.0, 70.0, 90.0),
    ('A. m. ligustica',  51.7, 44.0, 44.0, 36.0, 36.0, 34.0, 34.0, 16.0, 16.0, -6.0, 25.0, 40.0, 45.0, 55.0, 55.0, 100.0, 90.0, 95.0, 45.0, 70.0, 70.0, 90.0),
    ('A. m. carnica',    50.3, 42.0, 42.0, 36.0, 36.0, 34.0, 34.0, 15.0, 15.0, -6.0, 25.0, 40.0, 45.0, 55.0, 55.0, 100.0, 90.0, 95.0, 45.0, 70.0, 70.0, 90.0),
    ('A. m. mellifera',  50.0, 42.0, 42.0, 36.0, 36.0, 34.0, 34.0, 10.0, 10.0, -6.0, 25.0, 40.0, 50.0, 55.0, 55.0, 100.0, 90.0, 95.0, 50.0, 70.0, 70.0, 90.0);

DO $$
DECLARE
    hive_def RECORD;
    new_dev_id BIGINT;
    r_id BIGINT;
BEGIN
    FOR hive_def IN
        SELECT * FROM (VALUES
            (1,  'A. m. carnica'),
            (2,  'A. m. ligustica'),
            (3,  'A. m. jemenitica'),
            (4,  'A. m. mellifera'),
            (5,  'A. m. ligustica'),
            (6,  'A. m. jemenitica'),
            (7,  'A. m. carnica'),
            (8,  'A. m. mellifera'),
            (9,  'A. m. mellifera'),
            (10, 'A. m. carnica')
        ) AS t(num, race_name)
    LOOP
        SELECT id INTO r_id FROM bee_races WHERE name = hive_def.race_name;
        INSERT INTO devices (external_code, device_type, device_number, name)
        VALUES ('HIVE-' || LPAD(hive_def.num::text, 2, '0'), 'HIVE', hive_def.num, 'Ul #' || hive_def.num)
        RETURNING id INTO new_dev_id;

        INSERT INTO hives (device_id, hive_number, race_id)
        VALUES (new_dev_id, hive_def.num, r_id);
    END LOOP;
END $$;

INSERT INTO devices (external_code, device_type, device_number, name)
VALUES ('OUTDOOR-01', 'OUTDOOR', 1, 'Stacja zewnętrzna #1');