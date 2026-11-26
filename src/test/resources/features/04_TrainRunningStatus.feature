@TrainRunningStatus
Feature: Train Running Status
  As a train traveller
  I want to check the live running status of a train
  So that I can plan my journey

  @ST-001 @TrainRunningStatus @automated
  Scenario: ST-001 Open Live Train Status
    Given the user is on the Live Train Status page
    Then the Live Train Status page should be loaded

  @ST-002 @TrainRunningStatus @automated
  Scenario: ST-002 Check status using train number
    Given the user is on the Live Train Status page
    When the user enters the train "12657"
    And the user clicks Check Status
    Then the live status timeline should be displayed
    And the result should show the train number "12657"

  @ST-003 @TrainRunningStatus @automated
  Scenario: ST-003 Check status using train name
    Given the user is on the Live Train Status page
    When the user enters the train "Mas Bbs Sf Exp"
    And the user clicks Check Status
    Then the live status timeline should be displayed
    And the result should show the train name "Mas Bbs Sf Exp"

  @ST-004 @TrainRunningStatus @automated
  Scenario: ST-004 Check status with optional station
    Given the user is on the Live Train Status page
    When the user enters the train "12657"
    And the user enters the optional station "Katpadi"
    And the user clicks Check Status
    Then the live status timeline should be displayed

  @ST-005 @TrainRunningStatus @automated @negative
  Scenario: ST-005 Invalid train number
    # Automated part: no timeline for an invalid train. The exact no-result message text is not asserted.
    Given the user is on the Live Train Status page
    When the user enters the train "00000"
    And the user clicks Check Status
    Then no live status timeline should be displayed

  @ST-006 @TrainRunningStatus @automated @negative
  Scenario: ST-006 Blank train input
    Given the user is on the Live Train Status page
    When the user clicks Check Status
    Then a message should ask for the train name or number
    And no live status timeline should be displayed

  @manual @ST-007 @TrainRunningStatus
  Scenario: ST-007 Verify journey date/day
    # Not automated: Live data check; locators for this field are not available yet.
    # Test data: Valid train
    Given Valid status
    When Open Train Running Status
    And Search a valid train; review journey date/day
    Then Journey date/day should display

  @ST-008 @TrainRunningStatus @automated
  Scenario: ST-008 Verify departure and station details
    # Automated part: station-by-station timeline. The starting departure time stays manual.
    Given the user is on the Live Train Status page
    When the user enters the train "12657"
    And the user clicks Check Status
    Then the live status timeline should be displayed
    And the station-by-station details should be displayed

  @manual @ST-009 @TrainRunningStatus
  Scenario: ST-009 Verify ETA/ETD
    # Not automated: Live data check; locators for this field are not available yet.
    # Test data: Valid train
    Given Valid status
    When Open Train Running Status
    And Search a valid train; review ETA/ETD for stations where available
    Then Estimated arrival/departure should display where available

  @manual @ST-010 @TrainRunningStatus
  Scenario: ST-010 Verify delay information
    # Not automated: Live data check; locators for this field are not available yet.
    # Test data: Delayed train
    Given Delayed/live train
    When Open Train Running Status
    And Search a train with current delay information if available; review displayed delay
    Then Delay information should reflect current data where available

  @manual @ST-011 @TrainRunningStatus
  Scenario: ST-011 Verify platform number
    # Not automated: Live data check; locators for this field are not available yet.
    # Test data: Valid train
    Given Platform data available
    When Open Train Running Status
    And Search a valid train; review platform information where available
    Then Platform number should display where available

  @manual @ST-012 @TrainRunningStatus
  Scenario: ST-012 Verify distance information
    # Not automated: Live data check; locators for this field are not available yet.
    # Test data: Valid train
    Given Valid status
    When Open Train Running Status
    And Search a valid train; review distance information where available
    Then Distance covered and/or between stations should display where available
