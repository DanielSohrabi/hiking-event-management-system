-- Sample public trail and forecast data. Inserts are safe to rerun.
INSERT INTO invitations (id, invitation_code)
SELECT CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'DEV-HIKER-INVITE'
WHERE NOT EXISTS (
    SELECT 1 FROM invitations WHERE invitation_code = 'DEV-HIKER-INVITE'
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