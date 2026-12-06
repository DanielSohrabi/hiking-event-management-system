Feature: Generate Trail Usage Report

    Scenario: An administrator generates a trail usage report
        Given a signed-in administrator
        And an existing trail
        And a valid reporting period with a start date and end date
        And hikes exist on the trail during the reporting period
        When the application command generateTrailUsageReport is invoked
        Then a report is displayed for the selected trail and period
        And the report shows the number of hikes, participants, and cancelled hikes
        And no stored records are changed

    Scenario: Generating a report with no matching hikes
        Given a signed-in administrator
        And an existing trail and a valid reporting period
        And no hikes exist on the trail during the reporting period
        When the application command generateTrailUsageReport is invoked
        Then the report shows zero hikes, zero participants, and zero cancelled hikes

    Scenario: An administrator provides an invalid reporting period
        Given a signed-in administrator
        And an existing trail
        And the start date is after the end date
        When the application command generateTrailUsageReport is invoked
        Then the system requests corrected dates
        And no report is generated

    Scenario: A non-administrator requests a report
        Given a signed-in hiker without administrator privileges
        When the application command generateTrailUsageReport is invoked
        Then access is denied
        And no report is generated

    Scenario: An administrator requests an unknown trail
        Given a signed-in administrator
        And the selected reporting trail does not exist
        And a valid reporting period with a start date and end date
        When the application command generateTrailUsageReport is invoked
        Then the system requests an existing reporting trail
        And no report is generated

    Scenario: Report data is unavailable
        Given a signed-in administrator
        And an existing trail and a valid reporting period
        And the reporting data cannot be retrieved
        When the application command generateTrailUsageReport is invoked
        Then a reporting error is returned instead of partial totals
        And no report is generated
