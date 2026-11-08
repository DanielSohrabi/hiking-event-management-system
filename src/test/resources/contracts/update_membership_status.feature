Feature: Update Membership Status

    Scenario: An administrator updates a hiker's membership status
        Given the administrator is signed-in
        And there is an existing hiker
        When the application command updateMembershipStatus is invoked
        Then the hiker's membership status is updated from the status information