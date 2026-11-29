# Author: Juber Shaikh
Feature: New member registration

  @registration
  Scenario: Scenario: Progress through valid registration details to Step 3 without submitting
    Given I launch the GHA DISCOVERY application
    Then the home page should be visible with SignIn button
    When I click the home page Sign Up button
    Then registration Step 1 should be displayed
    When I fill Step 1 with random member details
    Then the Step 1 fields should contain the generated details
    When I click Next on registration Step 1
    Then registration Step 2 should be displayed
    And the registration email should match Step 1
    When I enter a password and confirm it
    Then both password fields should contain the entered password
    When I click Next on registration Step 2
    Then registration Step 3 should be displayed
    And the registration Confirm button should be visible

  @registration @negative
  Scenario: Prevent registration progression when passwords do not match
    Given I launch the GHA DISCOVERY application
    When I click the home page Sign Up button
    Then registration Step 1 should be displayed
    When I fill Step 1 with random member details
    And I click Next on registration Step 1
    Then registration Step 2 should be displayed
    When I enter mismatched registration passwords
    And I attempt to continue with mismatched passwords
    Then a password mismatch error should be displayed
    And registration should remain on Step 2