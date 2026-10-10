Feature: Record Leader Certification

    Scenario: An administrator records a leader certification for a hiker
        Given the administrator is signed-in
        And there is an existing hiker
        When the application command recordLeaderCertification is invoked
        Then a new leader certification is created
        And the leader certification is initialized from the certification information
        And the leader certification is set as the hiker's certification
        And the hiker's organizer level is set from the certification information