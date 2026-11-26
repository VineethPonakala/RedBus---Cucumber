@Signup
Feature: Signup
  As a new redBus user
  I want to see and use the Signup popup
  So that I can create an account with my mobile number, Google or a passkey

  Background:
    Given the user is on the redBus home page

  @SU-001 @Signup @automated
  Scenario: SU-001 Verify Signup popup
    # Automated part: popup and +91 country code. reCAPTCHA, Terms and Close option stay manual.
    When the user opens the Signup popup
    Then the authentication popup should be displayed
    And the country code "+91" should be displayed

  @SU-002 @Signup @automated
  Scenario: SU-002 Verify mobile number field
    When the user opens the Signup popup
    And the user enters the mobile number "98765"
    Then the mobile number field should contain "98765"

  @SU-003 @Signup @automated
  Scenario: SU-003 Verify valid 10-digit mobile number
    # Automated part: 10-digit number is accepted. Completing reCAPTCHA and checking Continue stays manual.
    When the user opens the Signup popup
    And the user enters the mobile number "9876543210"
    Then the mobile number field should hold exactly 10 digits

  @SU-004 @Signup @automated @negative
  Scenario Outline: SU-004 Verify mobile number less than 10 digits
    When the user opens the Signup popup
    And the user enters the mobile number "<mobile>"
    And the user clicks Continue
    Then the user should not be able to continue

    Examples:
      | mobile |
      | 98765432 |
      | 987654321 |

  @SU-005 @Signup @automated @negative
  Scenario: SU-005 Verify mobile field accepts only digits
    When the user opens the Signup popup
    And the user enters the mobile number "abc@#$"
    Then the mobile number field should not accept letters or special characters

  @SU-006 @Signup @automated @negative
  Scenario: SU-006 Verify maximum mobile number length
    When the user opens the Signup popup
    And the user enters the mobile number "98765432109"
    Then the mobile number field should accept at most 10 characters

  @manual @SU-007 @Signup
  Scenario: SU-007 Verify reCAPTCHA and Continue
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: Valid mobile
    Given Valid 10-digit number entered
    When Open Signup
    And Enter a valid 10-digit mobile number
    And Complete the reCAPTCHA
    And Verify the success indication
    And Click Continue
    Then reCAPTCHA should show successful tick and OTP screen should open

  @manual @SU-008 @Signup
  Scenario: SU-008 Verify OTP screen
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: 6-digit OTP
    Given Continue clicked
    When Complete the valid mobile-number Signup flow
    And Click Continue
    And Observe the OTP screen
    And Check the OTP input boxes and available controls
    Then Six OTP boxes, Verify OTP, mobile number and retry option should be displayed

  @manual @SU-009 @Signup
  Scenario: SU-009 Verify incorrect OTP
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: 123456
    Given OTP screen open
    When Open the OTP screen
    And Enter an incorrect 6-digit OTP
    And Click Verify OTP
    And Observe the message and OTP fields
    Then "Incorrect OTP" should be displayed and authentication should not complete

  @manual @SU-010 @Signup
  Scenario: SU-010 Verify OTP retry/resend
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: SMS retry
    Given Retry timer reaches 00:00
    When Open the OTP screen
    And Wait for the retry timer to reach 00:00
    And Click the available SMS retry option
    And Observe the retry count and timer
    Then SMS retry should become available and count should reduce after request

  @manual @SU-011 @Signup
  Scenario: SU-011 Verify OTP retry limit
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: SMS 3,2,1
    Given OTP retry available
    When Open the OTP screen
    And Wait for each retry timer to expire
    And Use each available SMS retry
    And Observe the retry count after each request
    And Check whether another retry is offered after the final retry
    Then Count should reduce and no further SMS retry should be offered after final retry

  @manual @SU-012 @Signup
  Scenario: SU-012 Verify Edit mobile number
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    Given OTP screen open
    When Open the OTP screen
    And Click Edit beside the mobile number
    And Observe the mobile-number screen and displayed number
    Then User should return to mobile-number screen with previous number displayed

  @manual @SU-013 @Signup
  Scenario: SU-013 Verify changing mobile number after Edit
    # Not automated: Needs a real OTP / reCAPTCHA, which cannot be automated.
    # Test data: New valid number
    Given Mobile-number screen after Edit
    When Click Edit on the OTP screen
    And Replace the existing number with another valid 10-digit number
    And Complete the reCAPTCHA
    And Click Continue
    And Observe the number displayed on the OTP screen
    Then OTP screen should display the new mobile number

  @SU-014 @Signup @automated
  Scenario: SU-014 Verify Passkey authentication
    # Automated part: the Face ID/fingerprint option is present. The OS passkey prompt itself stays manual.
    When the user opens the Signup popup
    Then the Passkey option should be displayed

  @manual @SU-015 @Signup
  Scenario: SU-015 Verify phone/tablet Passkey flow
    # Not automated: Needs a physical phone/tablet and QR scan.
    # Test data: Valid passkey device
    Given Passkey prompt open
    When Open the passkey prompt
    And Click Use a different passkey
    And Select phone/tablet
    And Scan the QR code
    And Follow the device instructions
    And Observe the authentication result
    Then QR page and device instructions should display; authentication should complete if verification succeeds

  @SU-016 @Signup @automated
  Scenario: SU-016 Verify Google Sign-In
    # Automated part: the Google option is present. Google account selection and sign-in stay manual.
    When the user opens the Signup popup
    Then the Google Sign-In option should be displayed
