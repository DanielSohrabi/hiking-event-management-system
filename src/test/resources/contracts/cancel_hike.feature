Feature: Cancel Hike

    Scenario: An organizer cancels their hike
        Given a signed-in organizer of an existing hike
        And the hike has not started and is not already cancelled
        And a cancellation reason is provided
        When the application command cancelHike is invoked
        Then the hike status is changed to cancelled
        And all confirmed and waitlisted sign-ups are changed to cancelled
        And the cancelling user and reason are recorded
        And affected hikers are notified by email with the reason

    Scenario: An administrator cancels a closed hike before it starts
        Given a signed-in administrator
        And an existing hike whose registration deadline has passed
        And the hike is closed and has not started
        And a cancellation reason is provided
        When the application command cancelHike is invoked
        Then the hike status is changed to cancelled
        And all confirmed and waitlisted sign-ups are changed to cancelled
        And the cancelling user and reason are recorded
        And affected hikers are notified by email with the reason

    Scenario: An unauthorized user attempts to cancel a hike
        Given a signed-in user who is neither the hike's organizer nor an administrator
        And an existing hike
        When the application command cancelHike is invoked
        Then access is denied
        And the hike and its sign-ups remain unchanged

    Scenario: Cancelling a hike that has already started
        Given a signed-in administrator
        And an existing hike that has already started
        When the application command cancelHike is invoked
        Then the system rejects the cancellation
        And the hike and its sign-ups remain unchanged

    Scenario: Cancelling a hike when email delivery fails
        Given a signed-in administrator
        And an existing hike that has not started and is not already cancelled
        And a cancellation reason is provided
        And email delivery is unavailable
        When the application command cancelHike is invoked
        Then the hike and its confirmed and waitlisted sign-ups are cancelled
        And the cancelling user and reason are recorded
        And failed notifications are retained for retry
