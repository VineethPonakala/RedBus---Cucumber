@BookaSeat
Feature: Book a Seat
  As a train traveller on redBus (redRail)
  I want to search trains, select a class and enter passenger details
  So that I can book a seat, and check my PNR status

  # ===== Search trains (TR) =====

  @TR-001 @BookaSeat @automated
  Scenario: TR-001 Open redRail train booking page
    Given the user is on the redRail train search page
    Then the redRail train search page should be loaded

  @TR-002 @BookaSeat @automated
  Scenario: TR-002 Verify From field
    Given the user is on the redRail train search page
    When the user selects the From station "MAS"
    Then the From field should contain "MAS" or "Chennai"

  @TR-003 @BookaSeat @automated
  Scenario: TR-003 Verify To field
    Given the user is on the redRail train search page
    When the user selects the To station "SBC"
    Then the To field should contain "SBC" or "Bangalore"

  @TR-004 @BookaSeat @automated
  Scenario: TR-004 Verify Swap control
    Given the user is on the redRail train search page
    And the user has selected From "MAS" and To "SBC"
    When the user swaps the stations
    Then the From and To stations should be exchanged

  @TR-005 @BookaSeat @automated
  Scenario: TR-005 Verify journey date selection
    Given the user is on the redRail train search page
    When the user selects a journey date
    Then the journey date should be selected

  @TR-006 @BookaSeat @automated
  Scenario: TR-006 Search trains with valid inputs
    Given the user is on the redRail train search page
    When the user selects the From station "MAS"
    And the user selects the To station "SBC"
    And the user selects a journey date
    And the user clicks Search Trains
    Then train results should be displayed

  @TR-007 @BookaSeat @automated @negative
  Scenario: TR-007 Search with same source and destination
    Given the user is on the redRail train search page
    When the user selects the From station "MAS"
    And the user selects the To station "MAS"
    And the user selects a journey date
    And the user clicks Search Trains
    Then the search should be blocked

  @TR-008 @BookaSeat @automated @negative
  Scenario: TR-008 Search without source
    Given the user is on the redRail train search page
    When the user selects the To station "SBC"
    And the user selects a journey date
    And the user clicks Search Trains
    Then the search should be blocked

  @TR-009 @BookaSeat @automated @negative
  Scenario: TR-009 Search without destination
    Given the user is on the redRail train search page
    When the user selects the From station "MAS"
    And the user selects a journey date
    And the user clicks Search Trains
    Then the search should be blocked

  @manual @TR-010 @BookaSeat
  Scenario: TR-010 Search without journey date
    # Not automated: Locator for a blank/cleared journey date is not available yet. Inspect the date control, then automate.
    # Test data: Missing date
    Given Search page open
    When Select From and To
    And Do not select a journey date
    And Click Search Trains
    And Observe validation
    Then Valid journey date should be required

  @TR-011 @BookaSeat @automated
  Scenario: TR-011 Verify train result details
    # Automated part: schedule times and travel classes. Name/number, duration, availability and fare are covered by TR-014 and TR-015 or stay manual.
    Given the user has searched trains from "MAS" to "SBC"
    Then the train results should show schedule details
    And the travel classes should be displayed

  @TR-012 @BookaSeat @automated
  Scenario: TR-012 Verify class selection
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects the first travel class
    Then the seat availability should be displayed

  @manual @TR-013 @BookaSeat
  Scenario: TR-013 Verify unavailable class
    # Not automated: Depends on live data: only appears for eligible trains/classes.
    # Test data: Unavailable class
    Given Result has unavailable class
    When Perform a valid train search
    And Identify an unavailable class if shown
    And Attempt to select/book it
    And Observe the availability state
    Then System should clearly show booking is unavailable

  @TR-014 @BookaSeat @automated
  Scenario: TR-014 Verify seat availability status
    # Automated part: an availability badge is shown. Checking each status value (AVL/RAC/WL) stays manual.
    Given the user has searched trains from "MAS" to "SBC"
    Then the seat availability should be displayed

  @TR-015 @BookaSeat @automated
  Scenario: TR-015 Verify fare display
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects the first travel class
    Then the fare should be displayed

  @manual @TR-016 @BookaSeat
  Scenario: TR-016 Verify connecting train option
    # Not automated: Depends on live data: only appears for eligible trains/classes.
    # Test data: Eligible route
    Given Direct options limited
    When Search a route with limited direct options if available
    And Review alternative results
    And Observe Connecting Trains where offered
    Then Connecting alternatives should be offered when available

  @manual @TR-017 @BookaSeat
  Scenario: TR-017 Verify Confirm feature
    # Not automated: Depends on live data: only appears for eligible trains/classes.
    # Test data: Eligible route
    Given Feature eligible
    When Search an eligible journey
    And Review availability/alternative options
    And Observe the Confirm feature where offered
    Then Confirm feature should be shown where eligible

  @manual @TR-018 @BookaSeat
  Scenario: TR-018 Verify Free Cancellation availability
    # Not automated: Depends on live data: only appears for eligible trains/classes.
    # Test data: Eligible train/class
    Given Feature eligible
    When Select an eligible train/class
    And Review booking options
    And Observe Free Cancellation and its terms where offered
    Then Free Cancellation should be shown only when eligible

  # ===== Passenger details, payment and confirmation (BK) =====

  @BK-001 @BookaSeat @automated
  Scenario Outline: BK-001 Select train for booking - train <train>
    # May need a logged-in user on the live site; see the project notes.
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects an available class of train "<train>"
    And the user clicks Book Seat
    Then the passenger details section should be displayed

    Examples:
      | train | name              |
      | 22625 | Sbc Double Deck   |
      | 12639 | Brindavan Sf Exp  |

  @BK-002 @BookaSeat @automated
  Scenario Outline: BK-002 Verify passenger details section - train <train>
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects an available class of train "<train>"
    And the user clicks Book Seat
    Then the passenger Name, Age and Gender fields should be displayed

    Examples:
      | train | name              |
      | 22625 | Sbc Double Deck   |
      | 12639 | Brindavan Sf Exp  |

  @manual @BK-003 @BookaSeat
  Scenario: BK-003 Enter valid passenger details
    # Not automated: Passenger/summary locators for this check are not available yet. Inspect the page, then automate.
    # Test data: Valid passenger
    Given Passenger section open
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Enter the required passenger name, age and gender; continue and review the entered details
    Then Details should be accepted and shown in summary

  @BK-004 @BookaSeat @automated @negative
  Scenario Outline: BK-004 Validate mandatory passenger fields - train <train>
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects an available class of train "<train>"
    And the user clicks Book Seat
    And the user clicks Continue to payment
    Then a validation message should be displayed

    Examples:
      | train | name              |
      | 22625 | Sbc Double Deck   |
      | 12639 | Brindavan Sf Exp  |

  @manual @BK-005 @BookaSeat
  Scenario: BK-005 Verify normal booking passenger limit
    # Not automated: Needs adding up to 7 passengers and (for Tatkal) an eligible train. Locators not available yet.
    # Test data: 7 passengers
    Given Normal booking
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Add passengers up to the permitted limit; attempt to add one more passenger; observe the result
    Then Up to 6 seats/berths should be allowed; 7th should be prevented

  @manual @BK-006 @BookaSeat
  Scenario: BK-006 Verify Tatkal passenger limit
    # Not automated: Needs adding up to 7 passengers and (for Tatkal) an eligible train. Locators not available yet.
    # Test data: 5 passengers
    Given Tatkal eligible
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Select Tatkal when eligible; add passengers up to the permitted limit; attempt one additional passenger; observe the result
    Then Up to 4 seats/berths should be allowed; 5th should be prevented

  @manual @BK-007 @BookaSeat
  Scenario: BK-007 Verify seat/berth preference
    # Not automated: Passenger/summary locators for this check are not available yet. Inspect the page, then automate.
    # Test data: Preference
    Given Passenger section open
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Review the available seat/berth preference; select one if offered; continue and review the selection
    Then Preference should be captured subject to railway allocation

  @manual @BK-008 @BookaSeat
  Scenario: BK-008 Verify contact details
    # Not automated: Passenger/summary locators for this check are not available yet. Inspect the page, then automate.
    # Test data: Valid contact
    Given Booking flow open
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Enter valid mobile/email contact details; continue; review the entered contact information
    Then Contact details should be accepted

  @BK-009 @BookaSeat @automated @negative
  Scenario Outline: BK-009 Validate invalid email - train <train>
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects an available class of train "<train>"
    And the user clicks Book Seat
    And the user enters the contact email "abc@" and mobile "9876543210"
    And the user clicks Continue to payment
    Then a validation message should be displayed

    Examples:
      | train | name              |
      | 22625 | Sbc Double Deck   |
      | 12639 | Brindavan Sf Exp  |

  # Seat booking for 4 different trains that run EVERY day of the week (Sun-Sat) on MAS -> SBC.
  # Each run goes up to the payment step and stops; no money is paid. Flows run afterwards for these trains.
  @BK-020 @BookaSeat @automated @booking
  Scenario Outline: BK-020 Book a seat up to payment - train <train> (<name>)
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects an available class of train "<train>"
    And the user clicks Book Seat
    Then the passenger details section should be displayed
    When the user enters passenger name "Test Passenger", age "30" and gender "Male"
    And the user adds the passenger
    And the user enters the contact email "test.user@example.com" and mobile "9876543210"
    Then the payment step should be reachable without paying
    And the train "<train>" is recorded as taken to the payment step

    Examples:
      | train | name                          |
      | 22625 | Sbc Double Deck (daily)       |
      | 12639 | Brindavan Sf Exp (daily)      |
      | 12607 | Lalbagh Sf Exp (daily)        |
      | 12657 | Mas Sbc Sf Mail (daily)       |

  # Goes on to the payment page through the IRCTC popup ("Check My Username", "I Know my Password"), Continue and the
  # refund popup ("I don't want Full Fare refund"), then types TEST debit card details. The Pay button is never clicked.
  # No IRCTC password is typed: if the site asks for one, the "payment page should be displayed" step reports what is on screen.
  @BK-021 @BookaSeat @payment @automated
  Scenario: BK-021 Reach the payment page and fill debit card details (payment is not submitted)
    Given the user has searched trains from "MAS" to "SBC"
    When the user selects an available class of train "22625"
    And the user clicks Book Seat
    Then the passenger details section should be displayed
    When the user enters passenger name "Test Passenger", age "30" and gender "Male"
    And the user adds the passenger
    And the user enters the contact email "test.user@example.com" and mobile "9876543210"
    And the user enters the IRCTC username from the configuration
    And the user proceeds to the payment page handling IRCTC and refund prompts
    Then the payment page should be displayed
    When the user selects the debit card payment option
    And the user enters the test debit card details from the configuration
    Then the debit card details should be filled without paying

  @manual @BK-010 @BookaSeat
  Scenario: BK-010 Verify Free Cancellation option
    # Not automated: Depends on eligible train/booking options on the live site.
    # Test data: Eligible booking
    Given Eligible train/class
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Review Free Cancellation for the eligible booking; select it if offered; review terms
    Then Option should be selectable and refund terms shown

  @manual @BK-011 @BookaSeat
  Scenario: BK-011 Verify Alternate Trip option
    # Not automated: Depends on eligible train/booking options on the live site.
    # Test data: Eligible booking
    Given Eligible waitlist booking
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Review Alternate Trip for the eligible waitlist booking; select it if required; review terms
    Then 3X refund condition should be shown for applicable fully waitlisted outcome

  @manual @BK-012 @BookaSeat
  Scenario: BK-012 Verify booking summary
    # Not automated: Passenger/summary locators for this check are not available yet. Inspect the page, then automate.
    Given Details entered
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Continue to the booking summary; review train, date, class, passengers and fare
    Then Train, date, class, passengers, fare and options should be correct

  @manual @BK-013 @BookaSeat
  Scenario: BK-013 Verify payment amount
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    Given Summary displayed
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Review the fare components and total amount before payment
    Then Total should match applicable fare/fees/options

  @manual @BK-014 @BookaSeat
  Scenario: BK-014 Verify payment methods
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    Given Payment page open
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Open the payment step; review the payment methods shown
    Then Available secure payment methods should display

  @manual @BK-015 @BookaSeat
  Scenario: BK-015 Handle payment failure
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    # Test data: Failure scenario
    Given Payment page open
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Use a controlled failed/cancelled payment scenario; observe the result and booking state
    Then Booking should not be falsely confirmed; recovery should be provided

  @manual @BK-016 @BookaSeat
  Scenario: BK-016 Verify IRCTC credential handoff
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    # Test data: Valid IRCTC account
    Given E-ticket stage reached
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Continue to the IRCTC authentication stage; observe the IRCTC handoff/login screen
    Then User should be diverted/handoff to IRCTC for credentials

  @manual @BK-017 @BookaSeat
  Scenario: BK-017 Verify IRCTC confirmation
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    # Test data: Valid IRCTC credentials
    Given IRCTC auth reached
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Enter valid IRCTC credentials in the IRCTC interface; complete authentication; observe the next stage
    Then Booking should continue toward confirmation

  @manual @BK-018 @BookaSeat
  Scenario: BK-018 Verify booking confirmation
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    # Test data: Successful booking
    Given Payment/IRCTC succeed
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And Complete the required booking, payment and IRCTC steps; observe the confirmation/PNR
    Then Confirmation/PNR should be displayed

  @manual @BK-019 @BookaSeat
  Scenario: BK-019 Verify ticket communication
    # Not automated: Payment / IRCTC / real booking. Never automated by design.
    # Test data: Confirmed booking
    Given Booking confirmed
    When Open Train Tickets/redRail
    And Perform a valid train search
    And Select the required train and class where applicable
    And After a successful booking, check the registered email and mobile/SMS for ticket information
    Then Ticket information should be sent through registered channels

  # ===== PNR status (PNR) =====

  @PNR-001 @BookaSeat @automated
  Scenario: PNR-001 Open PNR status page
    Given the user is on the PNR status page
    Then the PNR input and Check Status button should be displayed

  @manual @PNR-002 @BookaSeat
  Scenario: PNR-002 Check valid PNR
    # Not automated: Needs a real, current PNR (CNF / RAC / WL) to see a result.
    # Test data: Valid PNR
    Given PNR page open
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Current PNR details should display

  @PNR-003 @BookaSeat @automated @negative
  Scenario: PNR-003 Validate short PNR
    Given the user is on the PNR status page
    When the user enters the PNR "123456789"
    And the user clicks Check Status
    Then the PNR search should be blocked or show a validation message

  @PNR-004 @BookaSeat @automated @negative
  Scenario: PNR-004 Validate non-numeric PNR
    Given the user is on the PNR status page
    When the user enters the PNR "ABC@123"
    Then the PNR field should not accept letters or special characters

  @manual @PNR-005 @BookaSeat
  Scenario: PNR-005 Verify PNR result details
    # Not automated: Needs a real, current PNR (CNF / RAC / WL) to see a result.
    # Test data: Valid PNR
    Given Valid PNR
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Status and relevant passenger/seat/journey details should display

  @manual @PNR-006 @BookaSeat
  Scenario: PNR-006 Verify CNF status
    # Not automated: Needs a real, current PNR (CNF / RAC / WL) to see a result.
    # Test data: CNF
    Given Confirmed PNR
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Confirmed status and coach/berth details should display when available

  @manual @PNR-007 @BookaSeat
  Scenario: PNR-007 Verify RAC/WL status
    # Not automated: Needs a real, current PNR (CNF / RAC / WL) to see a result.
    # Test data: RAC/WL
    Given RAC/WL PNR
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Current RAC/WL status should display

  @manual @PNR-008 @BookaSeat
  Scenario: PNR-008 Open My Bookings
    # Not automated: Needs a logged-in account with an existing booking.
    # Test data: Existing booking
    Given Logged in with booking
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Train booking should be listed

  @manual @PNR-009 @BookaSeat
  Scenario: PNR-009 Verify train cancellation
    # Not automated: Needs a logged-in account with an existing booking.
    # Test data: Existing booking
    Given Confirmed booking
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Cancellation policy/charges should be shown and cancellation processed after confirmation

  @manual @PNR-010 @BookaSeat
  Scenario: PNR-010 Verify modification restriction
    # Not automated: Needs a logged-in account with an existing booking.
    # Test data: Existing booking
    Given Train booking exists
    When Open the relevant redBus page
    And Review the precondition/data for this test case
    And Perform the action described in the Test Scenario
    And Observe the application response
    And Compare the response with the Expected Result
    Then Railway booking modification should not be offered where redRail prohibits it
