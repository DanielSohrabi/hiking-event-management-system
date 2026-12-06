-- Sample public trail, forecast, and local demo data. Inserts are safe to rerun.
INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'DEV-HIKER-INVITE'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'DEV-HIKER-INVITE-1'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-1'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e5' AS uuid), 'DEV-HIKER-INVITE-2'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-2'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e6' AS uuid), 'DEV-HIKER-INVITE-3'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-3'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e7' AS uuid), 'DEV-HIKER-INVITE-4'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-4'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e8' AS uuid), 'DEV-HIKER-INVITE-5'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-5'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e9' AS uuid), 'DEV-HIKER-INVITE-6'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-6'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000ea' AS uuid), 'DEV-HIKER-INVITE-7'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-7'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000eb' AS uuid), 'DEV-HIKER-INVITE-8'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-8'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000ec' AS uuid), 'DEV-HIKER-INVITE-9'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-9'
);

INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000ed' AS uuid), 'DEV-HIKER-INVITE-10'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE-10'
);

INSERT INTO trails (
    id, name, type, surface, difficulty, parking_avail, hiking_permitted,
    open_season, open_start_month, open_end_month, sector, area,
    start_latitude, start_longitude, path
)
SELECT CAST('00000000-0000-0000-0000-0000000000e1' AS uuid),
       'Mer Bleue Boardwalk', 'BOARDWALK', 'BOARDWALK', 'EASY', TRUE, TRUE,
       'YEAR', 'January', 'December', 'Ottawa East', 'Greenbelt',
       45.4140, -75.5220, 'Accessible loop through the Mer Bleue wetland.'
WHERE NOT EXISTS (
    SELECT 1 FROM trails
    WHERE id = CAST('00000000-0000-0000-0000-0000000000e1' AS uuid)
);

INSERT INTO trails (
    id, name, type, surface, difficulty, parking_avail, hiking_permitted,
    open_season, open_start_month, open_end_month, sector, area,
    start_latitude, start_longitude, path
)
SELECT CAST('00000000-0000-0000-0000-0000000000e2' AS uuid),
       'Carp Ridge Trail', 'HIKING', 'NATURAL', 'MODERATE', TRUE, TRUE,
       'YEAR', 'January', 'December', 'Carp', 'Ottawa Valley',
       45.2680, -76.0180, 'Forest route with a gradual ridge climb.'
WHERE NOT EXISTS (
    SELECT 1 FROM trails
    WHERE id = CAST('00000000-0000-0000-0000-0000000000e2' AS uuid)
);

INSERT INTO weather_forecasts (
    id, trail_id, forecast_date, retrieved_date, condition_type,
    precipitation_predicted, temperature_value, temperature_unit
)
SELECT CAST('00000000-0000-0000-0000-0000000000f1' AS uuid),
       CAST('00000000-0000-0000-0000-0000000000e1' AS uuid),
       CURRENT_DATE + 1, CURRENT_DATE, 'CLOUDY', FALSE, 4.0, 'C'
WHERE NOT EXISTS (
    SELECT 1 FROM weather_forecasts
    WHERE id = CAST('00000000-0000-0000-0000-0000000000f1' AS uuid)
);

INSERT INTO weather_forecasts (
    id, trail_id, forecast_date, retrieved_date, condition_type,
    precipitation_predicted, temperature_value, temperature_unit
)
SELECT CAST('00000000-0000-0000-0000-0000000000f2' AS uuid),
       CAST('00000000-0000-0000-0000-0000000000e2' AS uuid),
       CURRENT_DATE + 1, CURRENT_DATE, 'RAIN', TRUE, 2.0, 'C'
WHERE NOT EXISTS (
    SELECT 1 FROM weather_forecasts
    WHERE id = CAST('00000000-0000-0000-0000-0000000000f2' AS uuid)
);

-- Reusable local demo hikers. These accounts use the DemoPass123! password.
INSERT INTO users (id, email, password_hash, role, enabled)
SELECT CAST('20000000-0000-0000-0000-000000000001' AS uuid),
       'demo.confirmed@example.test',
       '$2a$10$ivccum13dUbObddnMEb0dOa836SDw0TGm8GuAK2c/6QE.8Wfrm5ee',
       'HIKER', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM users
    WHERE id = CAST('20000000-0000-0000-0000-000000000001' AS uuid)
       OR email = 'demo.confirmed@example.test'
);

INSERT INTO users (id, email, password_hash, role, enabled)
SELECT CAST('20000000-0000-0000-0000-000000000002' AS uuid),
       'demo.waitlisted@example.test',
       '$2a$10$ivccum13dUbObddnMEb0dOa836SDw0TGm8GuAK2c/6QE.8Wfrm5ee',
       'HIKER', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM users
    WHERE id = CAST('20000000-0000-0000-0000-000000000002' AS uuid)
       OR email = 'demo.waitlisted@example.test'
);

INSERT INTO users (id, email, password_hash, role, enabled)
SELECT CAST('20000000-0000-0000-0000-000000000003' AS uuid),
       'demo.organizer@example.test',
       '$2a$10$ivccum13dUbObddnMEb0dOa836SDw0TGm8GuAK2c/6QE.8Wfrm5ee',
       'HIKER', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM users
    WHERE id = CAST('20000000-0000-0000-0000-000000000003' AS uuid)
       OR email = 'demo.organizer@example.test'
);

-- Local demo administrator; do not use this seeded credential outside development.
INSERT INTO users (id, email, password_hash, role, enabled)
SELECT CAST('20000000-0000-0000-0000-000000000004' AS uuid),
       'demo.admin@example.test',
       '$2a$10$ivccum13dUbObddnMEb0dOa836SDw0TGm8GuAK2c/6QE.8Wfrm5ee',
       'ADMINISTRATOR', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM users
    WHERE id = CAST('20000000-0000-0000-0000-000000000004' AS uuid)
       OR email = 'demo.admin@example.test'
);

INSERT INTO hikers (
    id, user_account_id, first_name, last_name, email, phone_number, date_of_birth,
    skill_level, membership_status, street, city, province, postal_code,
    emergency_contact_name, emergency_contact_phone
)
SELECT CAST('30000000-0000-0000-0000-000000000001' AS uuid),
       CAST('20000000-0000-0000-0000-000000000001' AS uuid),
       'Demo', 'Confirmed', 'demo.confirmed@example.test', '613-555-0101',
       DATE '1990-01-01', 'EXPERT', 'ACTIVE', '1 Demo Street', 'Ottawa',
       'Ontario', 'K1N 1A1', 'Demo Contact', '613-555-0102'
WHERE NOT EXISTS (
    SELECT 1 FROM hikers
    WHERE id = CAST('30000000-0000-0000-0000-000000000001' AS uuid)
       OR user_account_id = CAST('20000000-0000-0000-0000-000000000001' AS uuid)
);

INSERT INTO hikers (
    id, user_account_id, first_name, last_name, email, phone_number, date_of_birth,
    skill_level, membership_status, street, city, province, postal_code,
    emergency_contact_name, emergency_contact_phone
)
SELECT CAST('30000000-0000-0000-0000-000000000002' AS uuid),
       CAST('20000000-0000-0000-0000-000000000002' AS uuid),
       'Demo', 'Waitlisted', 'demo.waitlisted@example.test', '613-555-0103',
       DATE '1990-01-01', 'EXPERT', 'ACTIVE', '2 Demo Street', 'Ottawa',
       'Ontario', 'K1N 1A2', 'Demo Contact', '613-555-0104'
WHERE NOT EXISTS (
    SELECT 1 FROM hikers
    WHERE id = CAST('30000000-0000-0000-0000-000000000002' AS uuid)
       OR user_account_id = CAST('20000000-0000-0000-0000-000000000002' AS uuid)
);

INSERT INTO hikers (
    id, user_account_id, first_name, last_name, email, phone_number, date_of_birth,
    skill_level, membership_status, street, city, province, postal_code,
    emergency_contact_name, emergency_contact_phone, organizer_level, cert_id,
    cert_number, cert_issue_date, cert_expiry_date, cert_organizer_level
)
SELECT CAST('30000000-0000-0000-0000-000000000003' AS uuid),
       CAST('20000000-0000-0000-0000-000000000003' AS uuid),
       'Demo', 'Organizer', 'demo.organizer@example.test', '613-555-0105',
       DATE '1990-01-01', 'EXPERT', 'ACTIVE', '3 Demo Street', 'Ottawa',
       'Ontario', 'K1N 1A3', 'Demo Contact', '613-555-0106',
       'EXPERT', CAST('60000000-0000-0000-0000-000000000003' AS uuid),
       'DEMO-ORGANIZER-003', CURRENT_DATE - 1, CURRENT_DATE + 730, 'EXPERT'
WHERE NOT EXISTS (
    SELECT 1 FROM hikers
    WHERE id = CAST('30000000-0000-0000-0000-000000000003' AS uuid)
       OR user_account_id = CAST('20000000-0000-0000-0000-000000000003' AS uuid)
);

-- Four hikes with distinct capacities. The first is the only pre-seeded waitlist.
INSERT INTO hikes (
    id, creator_id, trail_id, title, description, capacity, difficulty,
    start_date, duration_seconds, registration_deadline,
    meeting_latitude, meeting_longitude, status
)
SELECT CAST('40000000-0000-0000-0000-000000000001' AS uuid),
       CAST('20000000-0000-0000-0000-000000000001' AS uuid),
       CAST('00000000-0000-0000-0000-0000000000e1' AS uuid),
       'Demo Waitlist Hike', 'Full demo hike with one confirmed and one waitlisted hiker.',
       1, 'EASY', CURRENT_DATE + 180 + TIME '10:00', 7200,
       CURRENT_DATE + 179 + TIME '10:00', 45.4140, -75.5220, 'FULL'
WHERE NOT EXISTS (
    SELECT 1 FROM hikes WHERE id = CAST('40000000-0000-0000-0000-000000000001' AS uuid)
);

INSERT INTO hikes (
    id, creator_id, trail_id, title, description, capacity, difficulty,
    start_date, duration_seconds, registration_deadline,
    meeting_latitude, meeting_longitude, status
)
SELECT CAST('40000000-0000-0000-0000-000000000002' AS uuid),
       CAST('20000000-0000-0000-0000-000000000001' AS uuid),
       CAST('00000000-0000-0000-0000-0000000000e2' AS uuid),
       'Demo Open Hike - Capacity 2', 'Open test hike with capacity for two.',
       2, 'MODERATE', CURRENT_DATE + 182 + TIME '10:00', 10800,
       CURRENT_DATE + 181 + TIME '10:00', 45.2680, -76.0180, 'OPEN'
WHERE NOT EXISTS (
    SELECT 1 FROM hikes WHERE id = CAST('40000000-0000-0000-0000-000000000002' AS uuid)
);

INSERT INTO hikes (
    id, creator_id, trail_id, title, description, capacity, difficulty,
    start_date, duration_seconds, registration_deadline,
    meeting_latitude, meeting_longitude, status
)
SELECT CAST('40000000-0000-0000-0000-000000000003' AS uuid),
       CAST('20000000-0000-0000-0000-000000000001' AS uuid),
       CAST('00000000-0000-0000-0000-0000000000e1' AS uuid),
       'Demo Open Hike - Capacity 3', 'Open test hike with capacity for three.',
       3, 'EASY', CURRENT_DATE + 184 + TIME '10:00', 14400,
       CURRENT_DATE + 183 + TIME '10:00', 45.4140, -75.5220, 'OPEN'
WHERE NOT EXISTS (
    SELECT 1 FROM hikes WHERE id = CAST('40000000-0000-0000-0000-000000000003' AS uuid)
);

INSERT INTO hikes (
    id, creator_id, trail_id, title, description, capacity, difficulty,
    start_date, duration_seconds, registration_deadline,
    meeting_latitude, meeting_longitude, status
)
SELECT CAST('40000000-0000-0000-0000-000000000004' AS uuid),
       CAST('20000000-0000-0000-0000-000000000001' AS uuid),
       CAST('00000000-0000-0000-0000-0000000000e2' AS uuid),
       'Demo Open Hike - Capacity 4', 'Open test hike with capacity for four.',
       4, 'MODERATE', CURRENT_DATE + 186 + TIME '10:00', 18000,
       CURRENT_DATE + 185 + TIME '10:00', 45.2680, -76.0180, 'OPEN'
WHERE NOT EXISTS (
    SELECT 1 FROM hikes WHERE id = CAST('40000000-0000-0000-0000-000000000004' AS uuid)
);

INSERT INTO hike_signups (id, hike_id, hiker_id, joined_at, status)
SELECT CAST('50000000-0000-0000-0000-000000000001' AS uuid),
       CAST('40000000-0000-0000-0000-000000000001' AS uuid),
       CAST('30000000-0000-0000-0000-000000000001' AS uuid),
       CURRENT_TIMESTAMP - INTERVAL '2' MINUTE, 'CONFIRMED'
WHERE NOT EXISTS (
    SELECT 1 FROM hike_signups WHERE id = CAST('50000000-0000-0000-0000-000000000001' AS uuid)
);

INSERT INTO hike_signups (id, hike_id, hiker_id, joined_at, status)
SELECT CAST('50000000-0000-0000-0000-000000000002' AS uuid),
       CAST('40000000-0000-0000-0000-000000000001' AS uuid),
       CAST('30000000-0000-0000-0000-000000000002' AS uuid),
       CURRENT_TIMESTAMP - INTERVAL '1' MINUTE, 'WAITLISTED'
WHERE NOT EXISTS (
    SELECT 1 FROM hike_signups WHERE id = CAST('50000000-0000-0000-0000-000000000002' AS uuid)
);