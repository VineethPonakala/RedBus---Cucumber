# redBus (redRail) - Cucumber BDD project

Cucumber + Selenium + TestNG version of the redBus manual test cases (88 cases, 5 modules).
Locators are reused unchanged from `redBus-Automation-Reviewed-v2.zip` (the `pages/` and `utils/` packages).

## Run (Java 17, Maven, Chrome)
```
mvn clean test                                              # all automated scenarios
mvn test -Dcucumber.filter.tags="@SU-001"                   # one test case
mvn test -Dcucumber.filter.tags="@Signup and @automated"    # one module
mvn test -Dcucumber.filter.tags="@aim"                      # book a seat, then check train status
```
Report: `target/cucumber-reports/report.html`. Failure screenshots: `screenshots/` and inside the report.
In Eclipse: import as Existing Maven Project, Maven > Update Project, then run `runners/TestRunner.java` as TestNG Test.

## How the pieces connect
| Piece | Where | Job |
|---|---|---|
| Feature files | `src/test/resources/features/*.feature` | Test cases in plain English (Excel -> Gherkin) |
| Step definitions | `stepdefinitions/` | Java behind each Gherkin line; call Page Objects |
| Page Objects + locators | `pages/` | From your automation project |
| Context | `context/TestContext.java` | Shares driver/pages between steps (PicoContainer) |
| Hooks | `hooks/Hooks.java` | Start/quit browser, screenshot on failure |
| Runner | `runners/TestRunner.java` | Chooses features, glue and tags |

## Tags
`@<TestCaseID>` (e.g. `@BK-004`), `@Signup @Login @BookaSeat @TrainRunningStatus @Flows`,
`@automated` (runs), `@manual` (kept for traceability, never run), `@negative`, `@aim`.

See `TRACEABILITY.csv` for every test case, whether it is automated, and why a case stays manual.
Payment, OTP/reCAPTCHA and IRCTC steps are never automated.

## Booking trains
Booking scenarios (BK-001, BK-002, BK-004, BK-009, FL-004, @aim) run once for each train in their `Examples:` table:
22625 Sbc Double Deck and 12639 Brindavan Sf Exp. The step `the user selects an available class of train "<number>"`
finds that train's card in the results and clicks one of its classes (preferring one with seats available).
To book another train, add a row to the `Examples:` table. Payment is never submitted.
