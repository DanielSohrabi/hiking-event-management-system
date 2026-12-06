Feature: Register Hiker

    Scenario: A visitor under 18 registers with a legal guardian's waiver
        Given a visitor
        And a valid invitation code
        And the visitor is under 18 years old
        When the application command registerHiker is invoked with the invitation code, the hiker information, and the legal guardian's name and accepted waiver
        Then a new user is created
        And a new hiker is created with an active membership
        And the legal guardian's name is recorded

    Scenario: A visitor who is 18 or older registers with a valid invitation code
        Given a visitor
        And a valid invitation code
        And the visitor is 18 years old or older
        When the application command registerHiker is invoked with the invitation code, the hiker information, and the accepted liability waiver
        Then a new user is created
        And a new hiker is created with an active membership

    Scenario: A visitor cannot register with an invitation code that has already been used
        Given a visitor
        And an invitation code that has already been used
        And the visitor is 18 years old or older
        When the application command registerHiker is invoked with the invitation code, the hiker information, and the accepted liability waiver
        Then no user is created
        And no hiker is created
