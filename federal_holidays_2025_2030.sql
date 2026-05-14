-- ============================================================
-- FEDERAL HOLIDAYS: 2025 – 2030
-- Source : federalholidays.net (OPM 5 U.S.C. § 6103 aligned)
-- Table  : FEDERAL_HOLIDAYS (holiday_date DATE, holiday_name VARCHAR, year INT)
-- Rule   : Observed dates used throughout (i.e. when the legal
--          holiday falls on Saturday → observed Friday;
--          falls on Sunday → observed Monday)
-- ============================================================

-- DDL (run once if table does not exist)
CREATE TABLE IF NOT EXISTS FEDERAL_HOLIDAYS (
    ID           BIGINT AUTO_INCREMENT PRIMARY KEY,
    HOLIDAY_DATE DATE         NOT NULL UNIQUE,
    HOLIDAY_NAME VARCHAR(100) NOT NULL,
    YEAR         INT          NOT NULL
);

-- ============================================================
-- 2025  (12 holidays – includes Inauguration Day)
-- ============================================================
-- NOTE: Inauguration Day (Jan 20, 2025) falls on the same date
--       as MLK Day. The HOLIDAY_DATE column is UNIQUE, so only
--       one row is inserted for Jan 20. Inauguration Day applies
--       only to federal employees in the Washington DC area.

INSERT INTO FEDERAL_HOLIDAYS (HOLIDAY_DATE, HOLIDAY_NAME, YEAR) VALUES
('2025-01-01', 'New Year''s Day',                       2025),
('2025-01-20', 'Birthday of Martin Luther King, Jr.',   2025),  -- Inauguration Day also observed this date (DC area only)
('2025-02-17', 'Washington''s Birthday',                2025),
('2025-05-26', 'Memorial Day',                          2025),
('2025-06-19', 'Juneteenth National Independence Day',  2025),
('2025-07-04', 'Independence Day',                      2025),
('2025-09-01', 'Labor Day',                             2025),
('2025-10-13', 'Columbus Day',                          2025),
('2025-11-11', 'Veterans Day',                          2025),
('2025-11-27', 'Thanksgiving Day',                      2025),
('2025-12-25', 'Christmas Day',                         2025);

-- ============================================================
-- 2026  (11 holidays)
-- Independence Day: Jul 4 falls on Saturday → observed Fri Jul 3
-- ============================================================
INSERT INTO FEDERAL_HOLIDAYS (HOLIDAY_DATE, HOLIDAY_NAME, YEAR) VALUES
('2026-01-01', 'New Year''s Day',                       2026),
('2026-01-19', 'Birthday of Martin Luther King, Jr.',   2026),
('2026-02-16', 'Washington''s Birthday',                2026),
('2026-05-25', 'Memorial Day',                          2026),
('2026-06-19', 'Juneteenth National Independence Day',  2026),
('2026-07-03', 'Independence Day (observed)',            2026),  -- Jul 4 falls on Saturday
('2026-09-07', 'Labor Day',                             2026),
('2026-10-12', 'Columbus Day',                          2026),
('2026-11-11', 'Veterans Day',                          2026),
('2026-11-26', 'Thanksgiving Day',                      2026),
('2026-12-25', 'Christmas Day',                         2026);

-- ============================================================
-- 2027  (11 holidays)
-- Juneteenth:    Jun 19 falls on Saturday → observed Fri Jun 18
-- Independence:  Jul 4  falls on Sunday   → observed Mon Jul 5
-- Christmas:     Dec 25 falls on Saturday → observed Fri Dec 24
-- ============================================================
INSERT INTO FEDERAL_HOLIDAYS (HOLIDAY_DATE, HOLIDAY_NAME, YEAR) VALUES
('2027-01-01', 'New Year''s Day',                       2027),
('2027-01-18', 'Birthday of Martin Luther King, Jr.',   2027),
('2027-02-15', 'Washington''s Birthday',                2027),
('2027-05-31', 'Memorial Day',                          2027),
('2027-06-18', 'Juneteenth National Independence Day (observed)', 2027),  -- Jun 19 falls on Saturday
('2027-07-05', 'Independence Day (observed)',            2027),  -- Jul 4 falls on Sunday
('2027-09-06', 'Labor Day',                             2027),
('2027-10-11', 'Columbus Day',                          2027),
('2027-11-11', 'Veterans Day',                          2027),
('2027-11-25', 'Thanksgiving Day',                      2027),
('2027-12-24', 'Christmas Day (observed)',               2027);  -- Dec 25 falls on Saturday

-- ============================================================
-- 2028  (11 holidays)
-- New Year's:  Jan 1 falls on Saturday  → observed Fri Dec 31, 2027
-- Veterans:    Nov 11 falls on Saturday → observed Fri Nov 10
-- ============================================================
-- IMPORTANT: New Year's Day 2028 is observed on 2027-12-31.
-- That date falls in calendar year 2027 but belongs to the 2028
-- holiday schedule. YEAR column is set to 2028 to reflect this.
-- The Dec 24, 2027 (Christmas observed) row above must be
-- inserted before this row (no date conflict).

INSERT INTO FEDERAL_HOLIDAYS (HOLIDAY_DATE, HOLIDAY_NAME, YEAR) VALUES
('2027-12-31', 'New Year''s Day (observed)',             2028),  -- Jan 1 2028 falls on Saturday
('2028-01-17', 'Birthday of Martin Luther King, Jr.',   2028),
('2028-02-21', 'Washington''s Birthday',                2028),
('2028-05-29', 'Memorial Day',                          2028),
('2028-06-19', 'Juneteenth National Independence Day',  2028),
('2028-07-04', 'Independence Day',                      2028),
('2028-09-04', 'Labor Day',                             2028),
('2028-10-09', 'Columbus Day',                          2028),
('2028-11-10', 'Veterans Day (observed)',                2028),  -- Nov 11 falls on Saturday
('2028-11-23', 'Thanksgiving Day',                      2028),
('2028-12-25', 'Christmas Day',                         2028);

-- ============================================================
-- 2029  (11 holidays)
-- Veterans Day: Nov 11 falls on Sunday → observed Mon Nov 12
-- Inauguration Day: Jan 20 falls on Saturday → DC area only,
--   Saturday workers excused; NO in-lieu day (per OPM guidance)
-- ============================================================
INSERT INTO FEDERAL_HOLIDAYS (HOLIDAY_DATE, HOLIDAY_NAME, YEAR) VALUES
('2029-01-01', 'New Year''s Day',                       2029),
('2029-01-15', 'Birthday of Martin Luther King, Jr.',   2029),
('2029-02-19', 'Washington''s Birthday',                2029),
('2029-05-28', 'Memorial Day',                          2029),
('2029-06-19', 'Juneteenth National Independence Day',  2029),
('2029-07-04', 'Independence Day',                      2029),
('2029-09-03', 'Labor Day',                             2029),
('2029-10-08', 'Columbus Day',                          2029),
('2029-11-12', 'Veterans Day (observed)',                2029),  -- Nov 11 falls on Sunday
('2029-11-22', 'Thanksgiving Day',                      2029),
('2029-12-25', 'Christmas Day',                         2029);

-- ============================================================
-- 2030  (11 holidays – all fall on weekdays, no shifts)
-- ============================================================
INSERT INTO FEDERAL_HOLIDAYS (HOLIDAY_DATE, HOLIDAY_NAME, YEAR) VALUES
('2030-01-01', 'New Year''s Day',                       2030),
('2030-01-21', 'Birthday of Martin Luther King, Jr.',   2030),
('2030-02-18', 'Washington''s Birthday',                2030),
('2030-05-27', 'Memorial Day',                          2030),
('2030-06-19', 'Juneteenth National Independence Day',  2030),
('2030-07-04', 'Independence Day',                      2030),
('2030-09-02', 'Labor Day',                             2030),
('2030-10-14', 'Columbus Day',                          2030),
('2030-11-11', 'Veterans Day',                          2030),
('2030-11-28', 'Thanksgiving Day',                      2030),
('2030-12-25', 'Christmas Day',                         2030);

-- ============================================================
-- VERIFICATION QUERIES
-- ============================================================

-- Total rows expected: 67 (11×6 years + 1 extra for 2025 Inauguration note excluded)
SELECT COUNT(*) AS total_holidays FROM FEDERAL_HOLIDAYS
WHERE YEAR BETWEEN 2025 AND 2030;

-- View all by year
SELECT YEAR, HOLIDAY_DATE, DAYNAME(HOLIDAY_DATE) AS DAY_OF_WEEK, HOLIDAY_NAME
FROM FEDERAL_HOLIDAYS
WHERE YEAR BETWEEN 2025 AND 2030
ORDER BY HOLIDAY_DATE;

-- Sanity check: no holiday should fall on a Saturday or Sunday
-- (all observed dates should already be weekdays)
SELECT HOLIDAY_DATE, HOLIDAY_NAME, YEAR, DAYNAME(HOLIDAY_DATE) AS DAY
FROM FEDERAL_HOLIDAYS
WHERE YEAR BETWEEN 2025 AND 2030
  AND DAYOFWEEK(HOLIDAY_DATE) IN (1, 7)   -- 1=Sunday, 7=Saturday
ORDER BY HOLIDAY_DATE;
-- Expected: 0 rows
