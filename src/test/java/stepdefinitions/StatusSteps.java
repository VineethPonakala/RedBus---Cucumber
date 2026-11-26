package stepdefinitions;

import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pages.TrainRunningStatusPage;

/** Live Train Running Status and PNR status steps. */
public class StatusSteps {

    private final TestContext context;

    public StatusSteps(TestContext context) {
        this.context = context;
    }

    // ---------- opening the pages ----------
    @Given("the user is on the Live Train Status page")
    public void theUserIsOnTheLiveTrainStatusPage() {
        context.setStatusPage(context.statusPage().openLiveTrainStatus());
    }

    @Given("the user is on the PNR status page")
    public void theUserIsOnThePnrStatusPage() {
        context.setStatusPage(context.statusPage().openPnrStatus());
    }

    @When("the user navigates to Live Train Status from the railway page")
    public void theUserNavigatesToLiveTrainStatusFromTheRailwayPage() {
        context.setStatusPage(context.searchPage().navigateToLiveTrainStatus());
    }

    @Then("the Live Train Status page should be loaded")
    public void theLiveTrainStatusPageShouldBeLoaded() {
        Assert.assertTrue(context.statusPage().isPageLoaded(), "Train input and Check Status button should be visible.");
    }

    @Then("the PNR input and Check Status button should be displayed")
    public void thePnrInputAndCheckStatusButtonShouldBeDisplayed() {
        Assert.assertTrue(context.statusPage().isPnrPageLoaded(), "PNR input and Check Status button should be visible.");
    }

    // ---------- live status ----------
    @When("the user enters the train {string}")
    public void theUserEntersTheTrain(String trainNameOrNumber) {
        context.statusPage().enterTrainNameOrNumber(trainNameOrNumber);
    }

    @When("the user enters the optional station {string}")
    public void theUserEntersTheOptionalStation(String station) {
        context.statusPage().enterOptionalStation(station);
    }

    @When("the user clicks Check Status")
    public void theUserClicksCheckStatus() {
        context.statusPage().clickCheckStatus();
    }

    @Then("the live status result for the booked train should be shown")
    public void theLiveStatusResultForTheBookedTrainShouldBeShown() {
        String outcome = context.statusPage().waitForLiveStatusOutcome();
        System.out.println("DIAG live status outcome: " + outcome);
        Assert.assertNotEquals(outcome, "none",
                "redBus showed neither a timeline nor a status message. " + context.statusPage().pageSnapshot());
    }

    @Then("the live status timeline should be displayed")
    public void theLiveStatusTimelineShouldBeDisplayed() {
        Assert.assertTrue(context.statusPage().isLiveStatusResultDisplayed(),
                "Live status timeline should be displayed. " + context.statusPage().pageSnapshot());
    }

    @Then("no live status timeline should be displayed")
    public void noLiveStatusTimelineShouldBeDisplayed() {
        Assert.assertFalse(context.statusPage().isLiveStatusResultDisplayed(), "No status timeline should be shown.");
    }

    @Then("the result should show the train number {string}")
    public void theResultShouldShowTheTrainNumber(String number) {
        Assert.assertTrue(context.statusPage().isTrainNumberDisplayed(number), "Result should show train number " + number);
    }

    @Then("the result should show the train name {string}")
    public void theResultShouldShowTheTrainName(String name) {
        Assert.assertTrue(context.statusPage().isTrainNameDisplayed(name), "Result should show train name " + name);
    }

    @Then("the station-by-station details should be displayed")
    public void theStationByStationDetailsShouldBeDisplayed() {
        Assert.assertTrue(context.statusPage().areStationDetailsDisplayed(), "Station timeline should be rendered.");
    }

    @Then("a message should ask for the train name or number")
    public void aMessageShouldAskForTheTrainNameOrNumber() {
        Assert.assertFalse(context.statusPage().getValidationErrorMessage().isEmpty(),
                "A validation message should request the train name/number.");
    }

    // ---------- PNR ----------
    @When("the user enters the PNR {string}")
    public void theUserEntersThePnr(String pnr) {
        context.statusPage().enterPnr(pnr);
    }

    @Then("the PNR search should be blocked or show a validation message")
    public void thePnrSearchShouldBeBlockedOrShowAValidationMessage() {
        TrainRunningStatusPage page = context.statusPage();
        Assert.assertTrue(!page.getValidationErrorMessage().isEmpty() || !page.isPnrResultDisplayed(),
                "Invalid PNR should trigger validation and must not return a PNR result.");
    }

    @Then("the PNR field should not accept letters or special characters")
    public void thePnrFieldShouldNotAcceptLettersOrSpecialCharacters() {
        String value = context.statusPage().getPnrInputValue();
        Assert.assertTrue(value == null || value.isEmpty() || value.matches("[0-9]*"),
                "Only digits should be accepted but the PNR field contains: " + value);
    }
}
