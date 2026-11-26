@Flows
Feature: Flows
  As a redBus user
  I want to move smoothly between screens
  So that signup, booking and status checks work end to end

  @manual @FL-001 @Flows
  Scenario: FL-001 Overall Signup flow
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: Valid mobile number
    Given User is on redBus and not logged in
    When Open redBus
    And Open redBus; Account → Signup; enter mobile number; complete reCAPTCHA; Continue; review OTP/authentication screen
    Then Signup flow should move through the expected authentication screens without an unexpected break

  @manual @FL-002 @Flows
  Scenario: FL-002 Overall Login flow
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: Valid mobile number
    Given User is on redBus and not logged in
    When Open redBus
    And Open redBus; Account → Login; enter mobile number; complete reCAPTCHA; Continue; review OTP/authentication screen
    Then Login flow should move through the expected authentication screens

  @FL-003 @Flows @automated
  Scenario: FL-003 Train booking navigation flow
    Given the user is on the redBus home page
    When the user navigates to Train Tickets from the home page
    Then the redRail train search page should be loaded
    When the user selects the From station "MAS"
    And the user selects the To station "SBC"
    And the user selects a journey date
    And the user clicks Search Trains
    Then train results should be displayed

  @manual @FL-005 @Flows
  Scenario: FL-005 Train booking to confirmation flow
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    # Test data: Valid booking data
    Given Passenger details entered and booking is eligible
    When Open redBus
    And Complete search, train/class selection and passenger details; review summary; proceed to payment/IRCTC authentication; observe confirmation
    Then The booking flow should proceed toward confirmation after successful required authentication and payment

  @FL-006 @Flows @automated
  Scenario: FL-006 Train running status flow
    Given the user is on the redRail train search page
    When the user navigates to Live Train Status from the railway page
    Then the Live Train Status page should be loaded
    When the user enters the train "12657"
    And the user clicks Check Status
    Then the live status timeline should be displayed
    And the result should show the train number "12657"

  @FL-007 @Flows @automated
  Scenario: FL-007 Navigation between assigned railway features
    Given the user is on the redRail train search page
    When the user navigates to Live Train Status from the railway page
    Then the Live Train Status page should be loaded
    When the user goes back in the browser
    Then the redRail train search page should be loaded

  @FL-008 @Flows @automated
  Scenario: FL-008 Back navigation flow
    Given the user is on the redBus home page
    When the user navigates to Train Tickets from the home page
    And the user goes back in the browser
    Then the browser URL should not contain "/railways"
    And the browser URL should contain "redbus.in"

  # Runs AFTER the Book-a-Seat feature (03_BookSeat sorts before 05_Flows): checks live status only for trains
  # that were taken to the payment step there. No booking happens in this feature.
  @FL-010 @Flows @automated
  Scenario Outline: FL-010 Check live status of the booked train - train <train>
    Given the train "<train>" was taken to the payment step in the booking run
    And the user is on the Live Train Status page
    Then the Live Train Status page should be loaded
    When the user enters the train "<train>"
    And the user clicks Check Status
    # Trains that already finished today's run get redBus's own "No running status available" message; that counts as the site's answer.
    Then the live status result for the booked train should be shown
    And the result should show the train number "<train>"

    Examples:
      | train | name                          |
      | 22625 | Sbc Double Deck (daily)       |
      | 12639 | Brindavan Sf Exp (daily)      |
      | 12607 | Lalbagh Sf Exp (daily)        |
      | 12657 | Mas Sbc Sf Mail (daily)       |
