CREATE TABLE IF NOT EXISTS jhi_date_time_wrapper (
    id BIGINT PRIMARY KEY,
    instant TIMESTAMP,
    local_date_time TIMESTAMP,
    offset_date_time TIMESTAMP,
    zoned_date_time TIMESTAMP,
    local_time TIME,
    offset_time TIME,
    local_date DATE
);
