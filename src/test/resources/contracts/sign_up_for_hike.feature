Feature: Sign Up for Hike
  As a signed-in Hiker
  I want to sign up for an open hike
  So that I can participate in club hiking events

  Background:
    Given the user is a signed-in hiker with an active membership
    And the selected hike is open
    And the difficulty of the hike is no more than one level above the hiker's skill level

  Scenario: Successful confirmed sign-up on a hike with available spots
    Given the selected hike has at least one spot available
    When the hiker selects the eligible open hike and confirms the sign-up
    Then a sign-up record is created and associated with the hiker
    And the sign-up status is set to confirmed
    And the system emails the hiker their confirmation
    And if this sign-up takes the final available spot, the hike status changes to full

  Scenario: Successful waitlisted sign-up on a full hike
    Given the selected hike is already full
    When the hiker selects the eligible open hike and confirms the sign-up
    Then a sign-up record is created and associated with the hiker
    And the sign-up status is set to waitlisted
    And the system emails the hiker their waitlist position