package stepdefinitions;

import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/** Steps shared by several modules: opening redBus, navigating, browser back, URL checks. */
public class CommonSteps {

    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the redBus home page")
    public void theUserIsOnTheRedBusHomePage() {
        context.home().open();
    }

    @When("the user navigates to Train Tickets from the home page")
    public void theUserNavigatesToTrainTicketsFromTheHomePage() {
        context.setSearchPage(context.home().navigateToTrainTickets());
    }

    @When("the user goes back in the browser")
    public void theUserGoesBackInTheBrowser() {
        context.driver().navigate().back();
    }

    @Then("the browser URL should contain {string}")
    public void theBrowserUrlShouldContain(String text) {
        String url = context.driver().getCurrentUrl();
        Assert.assertTrue(url.contains(text), "URL should contain '" + text + "' but was: " + url);
    }

    @Then("the browser URL should not contain {string}")
    public void theBrowserUrlShouldNotContain(String text) {
        String url = context.driver().getCurrentUrl();
        Assert.assertFalse(url.contains(text), "URL should not contain '" + text + "' but was: " + url);
    }
}
