Feature: Cancel Sign-Up

    Scenario: Cancel a confirmed sign-up on a full hike with a waitlist
        Given a signed-in hiker
        And the hike is full
        And the registration deadline has not passed
        And the hiker's sign-up status is confirmed
        And there is a waitlisted hiker
        When the application command cancelSignup is invoked
        Then the hiker's sign-up status is changed to cancelled
        And the first waitlisted hiker's sign-up status is changed to confirmed

    Scenario: Cancel a confirmed sign-up on a full hike with no waitlist
        Given a signed-in hiker
        And the hike is full
        And the registration deadline has not passed
        And the hiker's sign-up status is confirmed
        And there is no waitlisted hiker
        When the application command cancelSignup is invoked
        Then the hiker's sign-up status is changed to cancelled
        And the hike status is changed to open

    Scenario: Cancel a confirmed sign-up on an open hike
        Given a signed-in hiker
        And the hike is open
        And the registration deadline has not passed
        And the hiker's sign-up status is confirmed
        When the application command cancelSignup is invoked
        Then the hiker's sign-up status is changed to cancelled

    Scenario: Cancel a waitlisted sign-up
        Given a signed-in hiker
        And the hike is full
        And the registration deadline has not passed
        And the hiker's sign-up status is waitlisted
        When the application command cancelSignup is invoked
        Then the hiker's sign-up status is changed to cancelled
