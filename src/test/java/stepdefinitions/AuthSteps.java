package stepdefinitions;

import context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/** Signup and Login steps (both use the same authentication popup). */
public class AuthSteps {

    private final TestContext context;

    public AuthSteps(TestContext context) {
        this.context = context;
    }

    @When("the user opens the Signup popup")
    public void theUserOpensTheSignupPopup() {
        context.setAuthPage(context.home().clickSignUp());
    }

    @When("the user opens the Login popup")
    public void theUserOpensTheLoginPopup() {
        try {
            context.setAuthPage(context.home().clickLogin());
        } catch (org.openqa.selenium.NoSuchSessionException e) {
            // Chrome died mid-scenario: start a fresh browser and retry once.
            System.err.println("Browser session lost while opening Login; restarting browser and retrying.");
            utils.DriverFactory.quitDriver();
            utils.DriverFactory.initializeDriver(utils.ConfigReader.getProperty("browser", "chrome"));
            context.resetPages();
            context.home().open();
            context.setAuthPage(context.home().clickLogin());
        }
    }

    @Then("the authentication popup should be displayed")
    public void theAuthenticationPopupShouldBeDisplayed() {
        Assert.assertTrue(context.authPage().isAuthPopupDisplayed(), "Authentication popup should be displayed.");
    }

    @Then("the country code {string} should be displayed")
    public void theCountryCodeShouldBeDisplayed(String code) {
        Assert.assertTrue(context.authPage().getCountryCodeText().contains(code),
                "Country code " + code + " should be displayed.");
    }

    @When("the user enters the mobile number {string}")
    public void theUserEntersTheMobileNumber(String mobile) {
        context.authPage().enterMobileNumber(mobile);
    }

    @Then("the mobile number field should contain {string}")
    public void theMobileNumberFieldShouldContain(String expected) {
        Assert.assertTrue(context.authPage().getEnteredMobileNumber().contains(expected),
                "Mobile field should contain " + expected);
    }

    @Then("the mobile number field should hold exactly {int} digits")
    public void theMobileNumberFieldShouldHoldExactlyDigits(int count) {
        Assert.assertEquals(context.authPage().getEnteredMobileNumber().length(), count,
                "Mobile number should be exactly " + count + " digits.");
    }

    @Then("the mobile number field should not accept letters or special characters")
    public void theMobileNumberFieldShouldNotAcceptLettersOrSpecialCharacters() {
        String value = context.authPage().getEnteredMobileNumber();
        Assert.assertTrue(value.isEmpty() || value.matches("[0-9]*"),
                "Only digits should be accepted but the field contains: " + value);
    }

    @Then("the mobile number field should accept at most {int} characters")
    public void theMobileNumberFieldShouldAcceptAtMostCharacters(int max) {
        Assert.assertTrue(context.authPage().getEnteredMobileNumber().length() <= max,
                "Maximum length of " + max + " must be enforced.");
    }

    @When("the user clicks Continue")
    public void theUserClicksContinue() {
        context.authPage().clickContinue();
    }

    @Then("the user should not be able to continue")
    public void theUserShouldNotBeAbleToContinue() {
        boolean blocked = !context.authPage().isContinueButtonEnabled()
                || !context.authPage().getValidationErrorMessage().isEmpty();
        Assert.assertTrue(blocked, "Continue should be disabled or a validation message should be shown.");
    }

    @Then("the Passkey option should be displayed")
    public void thePasskeyOptionShouldBeDisplayed() {
        Assert.assertTrue(context.authPage().isPasskeyOptionDisplayed(), "Passkey option should be present.");
    }

    @Then("the Google Sign-In option should be displayed")
    public void theGoogleSignInOptionShouldBeDisplayed() {
        Assert.assertTrue(context.authPage().isGoogleSignInDisplayed(), "Google Sign-In option should be present.");
    }
}
