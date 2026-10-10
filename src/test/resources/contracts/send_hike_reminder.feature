Feature: Send Hike Reminder

    Scenario: Sending a hike reminder email with a weather warning
        Given a scheduled hike exists
        And at least one hiker has a confirmed sign-up for the scheduled hike
        And the current time is within the day before the scheduled hike is set to take place
        And the forecast for the hike's day predicts rain or snow
        When the application command sendHikeReminder is invoked
        Then all hikers who have a confirmed sign-up for the hike receive an email with the hike's date, start time, trail, and starting point
        And the email includes a warning

    Scenario: Sending a hike reminder email with clear weather
        Given a scheduled hike exists
        And at least one hiker has a confirmed sign-up for the scheduled hike
        And the current time is within the day before the scheduled hike is set to take place
        And the forecast for the hike's day does not predict rain or snow
        When the application command sendHikeReminder is invoked
        Then all hikers who have a confirmed sign-up for the hike receive an email with the hike's date, start time, trail, and starting point

    Scenario: Sending a hike reminder email with an unobtainable forecast
        Given a scheduled hike exists
        And at least one hiker has a confirmed sign-up for the scheduled hike
        And the current time is within the day before the scheduled hike is set to take place
        And the forecast for the hike's day is unobtainable
        When the application command sendHikeReminder is invoked
        Then all hikers who have a confirmed sign-up for the hike receive an email with the hike's date, start time, trail, and starting point