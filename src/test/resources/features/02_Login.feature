@Login
Feature: Login
  As an existing redBus user
  I want to see and use the Login popup
  So that I can sign in with my mobile number, Google or a passkey

  Background:
    Given the user is on the redBus home page

  @LG-001 @Login @automated
  Scenario: LG-001 Verify Login popup
    When the user opens the Login popup
    Then the authentication popup should be displayed

  @manual @LG-002 @Login
  Scenario: LG-002 Verify login using mobile and OTP
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: Valid mobile + OTP
    Given Login popup open
    When Open Login
    And Enter a valid 10-digit mobile number
    And Complete reCAPTCHA
    And Click Continue
    And Enter the valid OTP
    And Click Verify OTP
    And Observe the logged-in state
    Then User should be authenticated and logged in

  @manual @LG-003 @Login
  Scenario: LG-003 Verify login with invalid OTP
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: Incorrect OTP
    Given OTP screen open
    When Open Login and reach the OTP screen
    And Enter an incorrect 6-digit OTP
    And Click Verify OTP
    And Observe the message and login state
    Then Incorrect OTP should be shown and login should not complete

  @LG-004 @Login @automated
  Scenario: LG-004 Verify Google login
    # Automated part: the Google option is present. Google authentication stays manual.
    When the user opens the Login popup
    Then the Google Sign-In option should be displayed

  @LG-005 @Login @automated
  Scenario: LG-005 Verify Passkey login
    # Automated part: the passkey option is present. Passkey verification stays manual.
    When the user opens the Login popup
    Then the Passkey option should be displayed
