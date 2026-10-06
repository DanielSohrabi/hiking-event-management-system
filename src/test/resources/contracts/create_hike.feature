Feature: Create Hike

    Scenario: An organizer creates a hike
        Given a signed-in approved hiking organizer
        And complete hike information for an NCC trail where hiking is permitted
        And the hike date is within the trail's open season
        And the registration deadline is no more than two weeks before the hike date
        And the organizer's certification is valid on the hike date
        And the organizer's level is at least the trail's difficulty
        When the application command createHike is invoked
        Then a new hike is created with a unique identifier
        And the hike is initialized from the hike information
        And the hike's difficulty and meeting point come from the trail
        And the hike status is set to open
        And the organizer is recorded as the creator

    Scenario: An organizer provides invalid hike information
        Given a signed-in approved hiking organizer
        And the hike information is incomplete or violates the trail, season, or deadline requirements
        When the application command createHike is invoked
        Then the system reports a validation error
        And no hike is created

    Scenario: An organizer is not qualified to lead the hike
        Given a signed-in approved hiking organizer
        And the organizer's certification expires before the hike date or their level is below the trail's difficulty
        When the application command createHike is invoked
        Then the system rejects the request
        And no hike is created

    Scenario: Creating a hike when the NCC service is unavailable
        Given a signed-in approved hiking organizer
        And valid hike information
        And the NCC service is unavailable
        And previously obtained NCC trail data is sufficient for validation
        When the application command createHike is invoked
        Then the hike is created using the previously obtained trail data
        And the hike status is set to open
