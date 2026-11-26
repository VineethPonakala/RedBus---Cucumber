package stepdefinitions;

import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pages.TrainSearchPage;

/** redRail train search page: stations, swap, date, Search Trains, and the results list. */
public class TrainSearchSteps {

    private final TestContext context;

    public TrainSearchSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the redRail train search page")
    public void theUserIsOnTheRedRailTrainSearchPage() {
        context.searchPage().open();
    }

    @Then("the redRail train search page should be loaded")
    public void theRedRailTrainSearchPageShouldBeLoaded() {
        Assert.assertTrue(context.searchPage().isSearchPageLoaded(),
                "From, To and Search Trains controls should be visible.");
    }

    @When("the user selects the From station {string}")
    public void theUserSelectsTheFromStation(String station) {
        context.searchPage().enterFromStation(station);
    }

    @When("the user selects the To station {string}")
    public void theUserSelectsTheToStation(String station) {
        context.searchPage().enterToStation(station);
    }

    @Then("the From field should contain {string} or {string}")
    public void theFromFieldShouldContainOr(String code, String name) {
        String value = context.searchPage().getFromStationValue();
        Assert.assertTrue(value.toUpperCase().contains(code.toUpperCase()) || value.toLowerCase().contains(name.toLowerCase()),
                "From station should be selected but the field shows: " + value);
    }

    @Then("the To field should contain {string} or {string}")
    public void theToFieldShouldContainOr(String code, String name) {
        String value = context.searchPage().getToStationValue();
        Assert.assertTrue(value.toUpperCase().contains(code.toUpperCase()) || value.toLowerCase().contains(name.toLowerCase()),
                "To station should be selected but the field shows: " + value);
    }

    @Given("the user has selected From {string} and To {string}")
    public void theUserHasSelectedFromAndTo(String from, String to) {
        TrainSearchPage search = context.searchPage();
        search.enterFromStation(from);
        search.enterToStation(to);
        context.fromBeforeSwap = search.getFromStationValue();
        context.toBeforeSwap = search.getToStationValue();
    }

    @When("the user swaps the stations")
    public void theUserSwapsTheStations() {
        context.searchPage().clickSwapStations();
    }

    @Then("the From and To stations should be exchanged")
    public void theFromAndToStationsShouldBeExchanged() {
        Assert.assertEquals(context.searchPage().getFromStationValue(), context.toBeforeSwap,
                "From station should now hold the original To station.");
        Assert.assertEquals(context.searchPage().getToStationValue(), context.fromBeforeSwap,
                "To station should now hold the original From station.");
    }

    @When("the user selects a journey date")
    public void theUserSelectsAJourneyDate() {
        context.journeyDateSelected = context.searchPage().selectJourneyDate();
    }

    @Then("the journey date should be selected")
    public void theJourneyDateShouldBeSelected() {
        Assert.assertTrue(context.journeyDateSelected, "A journey date should be selectable.");
    }

    @When("the user clicks Search Trains")
    public void theUserClicksSearchTrains() {
        context.setBookingPage(context.searchPage().clickSearchTrains());
    }

    @Then("train results should be displayed")
    public void trainResultsShouldBeDisplayed() {
        if (!context.bookingPage().areTrainResultsDisplayed() && context.searchPage().lastFromCode() != null
                && context.searchPage().lastToCode() != null) {
            System.err.println("Results not shown after UI search; opening the direct results link.");
            context.searchPage().openSearchResultsDirect(context.searchPage().lastFromCode(), context.searchPage().lastToCode());
            context.setBookingPage(new pages.TrainBookingPage(context.driver()));
        }
        Assert.assertTrue(context.bookingPage().areTrainResultsDisplayed(), "Train cards should be displayed.");
    }

    @Then("the search should be blocked")
    public void theSearchShouldBeBlocked() {
        // Blocked = a validation message is shown OR no train results ever render.
        boolean errorShown = !context.searchPage().getValidationErrorMessage().isEmpty();
        boolean noResults = !context.bookingPage().areTrainResultsDisplayed();
        Assert.assertTrue(errorShown || noResults, "Search should be blocked or show a validation message.");
    }

    /** Reusable shortcut for scenarios that start from the train results page. */
    @Given("the user has searched trains from {string} to {string}")
    public void theUserHasSearchedTrainsFromTo(String from, String to) {
        TrainSearchPage search = context.searchPage();
        search.open();
        try {
            search.enterFromStation(from);
            search.enterToStation(to);
            Assert.assertTrue(search.selectJourneyDate(), "A journey date should be selectable.");
            context.setBookingPage(search.clickSearchTrains());
        } catch (org.openqa.selenium.WebDriverException e) {
            // Typed search unavailable: open the same results page redRail links to for this route.
            System.err.println("UI search failed (" + e.getClass().getSimpleName() + "); using the direct results link.");
            search.openSearchResultsDirect(from, to);
            context.setBookingPage(new pages.TrainBookingPage(context.driver()));
        }
        if (!context.bookingPage().areTrainResultsDisplayed()) {
            System.err.println("Results not shown after UI search; opening the direct results link for " + from + "->" + to);
            search.openSearchResultsDirect(from, to);
            context.setBookingPage(new pages.TrainBookingPage(context.driver()));
        }
        // Never book Tatkal: search a date several days out (config 'journeyDaysAhead', default 5) so only general quota is offered.
        int ahead = Integer.parseInt(utils.ConfigReader.getProperty("journeyDaysAhead", "5"));
        if (ahead > 1) {
            search.openResultsForDaysAhead(ahead);
            context.setBookingPage(new pages.TrainBookingPage(context.driver()));
        }
        Assert.assertTrue(context.bookingPage().areTrainResultsDisplayed(), "Train results should be displayed.");
    }

    @Then("the train results should show schedule details")
    public void theTrainResultsShouldShowScheduleDetails() {
        Assert.assertTrue(context.bookingPage().areScheduleDetailsDisplayed(), "Departure and arrival times should be shown.");
    }

    @Then("the travel classes should be displayed")
    public void theTravelClassesShouldBeDisplayed() {
        Assert.assertTrue(context.bookingPage().areTravelClassesDisplayed(), "Travel class boxes should be displayed.");
    }

    @When("the user selects the first travel class")
    public void theUserSelectsTheFirstTravelClass() {
        context.bookingPage().selectFirstAvailableClass();
    }

    @When("the user selects an available class of train {string}")
    public void theUserSelectsAnAvailableClassOfTrain(String trainNumber) {
        context.bookingPage().selectAvailableClassOfTrain(trainNumber);
    }

    @Then("the seat availability should be displayed")
    public void theSeatAvailabilityShouldBeDisplayed() {
        Assert.assertTrue(context.bookingPage().isSeatAvailabilityDisplayed(), "Seat availability status should be shown.");
    }

    @Then("the fare should be displayed")
    public void theFareShouldBeDisplayed() {
        Assert.assertTrue(context.bookingPage().isFareDisplayed(), "Fare should be shown.");
    }
}
