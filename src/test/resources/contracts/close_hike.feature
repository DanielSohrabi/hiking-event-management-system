Feature: Close Hike

    Scenario: A hike reaches its registration deadline
        Given a scheduled hike exists
        And the registration deadline for the hike has been reached
        When the application command closeHike is invoked
        Then the hike is marked as "closed" within the system
        And the hike closed event is emitted
        And hikers are unable to sign up for this hike
        And hikers who have already signed up for the hike are unable to cancel their sign-up
