CREATE TABLE holiday_calendars
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE holiday_calendar_dates
(
    id                   BIGSERIAL PRIMARY KEY,
    holiday_calendar_id  BIGINT NOT NULL REFERENCES holiday_calendars (id) ON DELETE CASCADE,
    holiday_date         DATE NOT NULL,
    name                 VARCHAR(100),
    CONSTRAINT uk_holiday_calendar_date UNIQUE (holiday_calendar_id, holiday_date)
);

CREATE TABLE business_calendars
(
    id                   BIGSERIAL PRIMARY KEY,
    name                 VARCHAR(100) NOT NULL,
    timezone             VARCHAR(50) NOT NULL DEFAULT 'Europe/Istanbul',
    holiday_calendar_id  BIGINT REFERENCES holiday_calendars (id)
);

CREATE TABLE business_calendar_hours
(
    id           BIGSERIAL PRIMARY KEY,
    calendar_id  BIGINT NOT NULL REFERENCES business_calendars (id) ON DELETE CASCADE,
    day_of_week  SMALLINT NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    start_time   TIME NOT NULL,
    end_time     TIME NOT NULL,
    CONSTRAINT chk_business_calendar_hours_range CHECK (end_time > start_time),
    CONSTRAINT uk_business_calendar_hours_day UNIQUE (calendar_id, day_of_week)
);

-- NULL = today's behaviour: the policy's SLA runs continuously (24/7), unchanged for every
-- existing policy until an admin explicitly assigns a calendar.
ALTER TABLE sla_policies ADD COLUMN calendar_id BIGINT REFERENCES business_calendars (id);

INSERT INTO holiday_calendars (name) VALUES ('Türkiye Resmi Tatilleri');

INSERT INTO holiday_calendar_dates (holiday_calendar_id, holiday_date, name)
SELECT id, date_value, holiday_name FROM holiday_calendars,
    (VALUES
        (DATE '2026-01-01', 'Yılbaşı'),
        (DATE '2026-04-23', 'Ulusal Egemenlik ve Çocuk Bayramı'),
        (DATE '2026-05-01', 'Emek ve Dayanışma Günü'),
        (DATE '2026-05-19', 'Atatürk''ü Anma, Gençlik ve Spor Bayramı'),
        (DATE '2026-07-15', 'Demokrasi ve Milli Birlik Günü'),
        (DATE '2026-08-30', 'Zafer Bayramı'),
        (DATE '2026-10-29', 'Cumhuriyet Bayramı')
    ) AS holidays(date_value, holiday_name)
WHERE holiday_calendars.name = 'Türkiye Resmi Tatilleri';

INSERT INTO business_calendars (name, timezone, holiday_calendar_id)
SELECT 'Hafta İçi Mesai (09:00-18:00)', 'Europe/Istanbul', id FROM holiday_calendars WHERE name = 'Türkiye Resmi Tatilleri';

INSERT INTO business_calendar_hours (calendar_id, day_of_week, start_time, end_time)
SELECT bc.id, day, TIME '09:00', TIME '18:00'
FROM business_calendars bc, generate_series(1, 5) AS day
WHERE bc.name = 'Hafta İçi Mesai (09:00-18:00)';
