Feature: Browse Hikes

    Scenario: Visitor lists all open hikes sorted by date
        Given a visitor
        And there are open hikes
        When the application command browseHikes is invoked with no search criteria
        Then the open hikes are returned sorted by date
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Signed-in hiker lists all open hikes matching the hiker's skill level by date
        Given a signed-in hiker
        And there are open hikes at several difficulty levels
        When the application command browseHikes is invoked with no search criteria
        Then the open hikes matching the hiker's skill level and one skill level above are returned by date
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Visitor searches open hikes by trail name
        Given a visitor
        And there are open hikes on several trails
        When the application command browseHikes is invoked with a trail name
        Then the open hikes on that trail are returned
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Signed-in hiker searches open hikes by trail name
        Given a signed-in hiker
        And there are open hikes on several trails
        When the application command browseHikes is invoked with a trail name
        Then the open hikes on that trail matching the hiker's skill level and one skill level above are returned
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Visitor searches open hikes by date
        Given a visitor
        And there are open hikes on several dates
        When the application command browseHikes is invoked with a date
        Then the open hikes on that date are returned
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Signed-in hiker searches open hikes by date
        Given a signed-in hiker
        And there are open hikes on several dates
        When the application command browseHikes is invoked with a date
        Then the open hikes on that date matching the hiker's skill level and one skill level above are returned
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Visitor searches open hikes by difficulty
        Given a visitor
        And there are open hikes at several difficulty levels
        When the application command browseHikes is invoked with a difficulty level
        Then the open hikes with that difficulty level are returned
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: Signed-in hiker searches open hikes by difficulty
        Given a signed-in hiker
        And there are open hikes at several difficulty levels
        When the application command browseHikes is invoked with a difficulty level
        Then the open hikes with that difficulty level matching the hiker's skill level and one skill level above are returned
        And each hike shows its information, organizer, and number of remaining spots

    Scenario: No open hikes match the search
        Given a visitor
        And there are open hikes, none of which match the search criteria
        When the application command browseHikes is invoked with search criteria
        Then an empty list is returned

    Scenario: Hikes that are not open are not shown
        Given a visitor
        And there are open hikes
        And there are hikes that are full, closed, or cancelled
        When the application command browseHikes is invoked with no search criteria
        Then the open hikes are returned
        And the hikes that are full, closed, or cancelled are not returned