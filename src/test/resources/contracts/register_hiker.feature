Feature: Register Hiker

    Scenario: A visitor enters an invalid invitation code
        Given a visitor
        And an invitation code that is not valid
        When the application command registerHiker is invoked with the invitation code
        Then the system reports an invalid invitation code error
        And no hiker is created

    Scenario: A visitor under 18 registers with a legal guardian's waiver
        Given a visitor
        And a valid invitation code
        And the visitor is under 18 years old
        When the application command registerHiker is invoked with the invitation code, the hiker information, and the legal guardian's name and accepted waiver
        Then a new hiker is created with an active membership
        And the legal guardian's name is recorded
        And the hiker is signed in

    Scenario: A visitor under 18 registers without a legal guardian's waiver
        Given a visitor who is not registered
        And a valid invitation code
        And the visitor is under 18 years old
        When the application command registerHiker is invoked without a legal guardian's name or accepted waiver
        Then the registration is rejected
        And no hiker is created

    Scenario: A visitor who is 18 or older registers with a valid invitation code
        Given a visitor
        And a valid invitation code
        And the visitor is 18 years old or older
        When the application command registerHiker is invoked with the invitation code, the hiker information, and the accepted liability waiver
        Then a new hiker is created with an active membership
        And the hiker is signed in