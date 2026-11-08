Feature: Update hiker's personal information

    Scenario: Update the hikers personal information
        Given the hiker is signed-in
        When the application command updatePersonalInformation is invoked
        Then the hiker's data is updated from the hiker information