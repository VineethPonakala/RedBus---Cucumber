package stepdefinitions;

import context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pages.TrainBookingPage;

/** Book-a-seat steps: from selecting a train to the payment step. Payment is NEVER submitted. */
public class BookingSteps {

    private final TestContext context;

    public BookingSteps(TestContext context) {
        this.context = context;
    }

    @When("the user clicks Book Seat")
    public void theUserClicksBookSeat() {
        context.bookingPage().clickBookSeat();
    }

    @Then("the passenger details section should be displayed")
    public void thePassengerDetailsSectionShouldBeDisplayed() {
        TrainBookingPage booking = context.bookingPage();
        if (!booking.isPassengerSectionDisplayed() && booking.isLoginRequired()) {
            Assert.fail("redBus asked for login before the passenger form. Log in once in the Chrome profile set by "
                    + "'chromeProfileDir' in config.properties, then re-run.");
        }
        Assert.assertTrue(booking.isPassengerSectionDisplayed(), "Passenger details section should be opened.");
        booking.assertNotTatkalQuota();
    }

    @Then("the passenger Name, Age and Gender fields should be displayed")
    public void thePassengerNameAgeAndGenderFieldsShouldBeDisplayed() {
        TrainBookingPage booking = context.bookingPage();
        if (!booking.isPassengerNameDisplayed() && booking.isLoginRequired()) {
            Assert.fail("redBus asked for login before the passenger form (set 'chromeProfileDir' in config.properties to a logged-in Chrome profile).");
        }
        Assert.assertTrue(booking.isPassengerNameDisplayed(), "Passenger Name field should be displayed.");
        Assert.assertTrue(booking.isPassengerAgeDisplayed(), "Passenger Age field should be displayed.");
        Assert.assertTrue(booking.isGenderGroupDisplayed(), "Gender options should be displayed.");
    }

    @When("the user clicks Continue to payment")
    public void theUserClicksContinueToPayment() {
        context.bookingPage().clickProceedToPay();
    }

    @Then("a validation message should be displayed")
    public void aValidationMessageShouldBeDisplayed() {
        Assert.assertFalse(context.bookingPage().getValidationMessage().isEmpty(), "A validation message should be shown.");
    }

    @When("the user enters the contact email {string} and mobile {string}")
    public void theUserEntersTheContactEmailAndMobile(String email, String mobile) {
        context.bookingPage().enterContactDetails(email, mobile);
    }

    @When("the user enters passenger name {string}, age {string} and gender {string}")
    public void theUserEntersPassengerNameAgeAndGender(String name, String age, String gender) {
        context.bookingPage().enterPassengerDetails(name, age, gender);
    }

    @When("the user adds the passenger")
    public void theUserAddsThePassenger() {
        context.bookingPage().addPassenger();
    }

    @Then("the payment step should be reachable without paying")
    public void thePaymentStepShouldBeReachableWithoutPaying() {
        Assert.assertTrue(context.bookingPage().isPaymentStepReachable(), "Payment step should be reachable (not submitted).");
    }

    // ---- Payment page: card details are typed, the Pay button is NEVER clicked ----
    @Then("the payment page should be displayed")
    public void thePaymentPageShouldBeDisplayed() {
        boolean shown = context.bookingPage().isPaymentPageDisplayed();
        Assert.assertTrue(shown, "Payment page / card form should be displayed. Continue did not reach it: "
                + context.bookingPage().paymentBlockerSnapshot());
    }

    @When("the user selects the debit card payment option")
    public void theUserSelectsTheDebitCardPaymentOption() {
        context.bookingPage().selectDebitCardOption();
    }

    @When("the user enters the test debit card details from the configuration")
    public void theUserEntersTheTestDebitCardDetailsFromTheConfiguration() {
        context.bookingPage().enterDebitCardDetails(
                utils.ConfigReader.getProperty("cardNumber", "4111111111111111"),
                utils.ConfigReader.getProperty("cardName", "Test Passenger"),
                utils.ConfigReader.getProperty("cardExpiry", "12/30"),
                utils.ConfigReader.getProperty("cardCvv", "123"));
    }

    @Then("the debit card details should be filled without paying")
    public void theDebitCardDetailsShouldBeFilledWithoutPaying() {
        Assert.assertTrue(context.bookingPage().isCardNumberFilled(utils.ConfigReader.getProperty("cardNumber", "4111111111111111")),
                "Card number field should hold the entered digits (Pay is not clicked).");
    }

    @When("the user enters the IRCTC username from the configuration")
    public void theUserEntersTheIrctcUsernameFromTheConfiguration() {
        String username = utils.ConfigReader.getProperty("irctcUsername", "");
        Assert.assertFalse(username.trim().isEmpty(), "Set irctcUsername in config.properties (username only - no password/OTP).");
        context.bookingPage().enterIrctcUsername(username.trim());
    }

    // ---- Booking order: Book-a-Seat runs record the train; Flows then check status only for booked trains ----
    @Then("the train {string} is recorded as taken to the payment step")
    public void theTrainIsRecordedAsTakenToThePaymentStep(String train) {
        utils.BookedTrains.add(train);
    }

    @io.cucumber.java.en.Given("the train {string} was taken to the payment step in the booking run")
    public void theTrainWasTakenToThePaymentStepInTheBookingRun(String train) {
        Assert.assertTrue(utils.BookedTrains.contains(train),
                "Train " + train + " was not booked up to payment in the Book-a-Seat run, so its flow is not checked. Booked so far: "
                        + utils.BookedTrains.all());
    }

    @When("the user proceeds to the payment page handling IRCTC and refund prompts")
    public void theUserProceedsToThePaymentPageHandlingIrctcAndRefundPrompts() {
        boolean reached = context.bookingPage().proceedToPaymentPage();
        System.out.println("DIAG payment page reached: " + reached);
    }
}
