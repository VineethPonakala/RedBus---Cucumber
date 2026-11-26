package context;

import org.openqa.selenium.WebDriver;
import pages.HomePage;
import pages.SignupPage;
import pages.TrainBookingPage;
import pages.TrainRunningStatusPage;
import pages.TrainSearchPage;
import utils.DriverFactory;

/**
 * Holds everything the steps of ONE scenario need to share (driver, current pages, remembered values).
 * PicoContainer creates a fresh TestContext for every scenario and injects the same instance
 * into every step-definition class and into Hooks, so steps written in different classes can cooperate.
 */
public class TestContext {

    private HomePage homePage;
    private SignupPage authPage;                 // Signup and Login share the same popup (LoginPage extends SignupPage)
    private TrainSearchPage searchPage;
    private TrainBookingPage bookingPage;
    private TrainRunningStatusPage statusPage;

    // values remembered between steps
    public boolean journeyDateSelected;
    public String fromBeforeSwap;
    public String toBeforeSwap;

    /** Forget cached pages (needed after the browser is restarted mid-scenario). */
    public void resetPages() {
        homePage = null; authPage = null; searchPage = null; bookingPage = null; statusPage = null;
    }

    public WebDriver driver() {
        return DriverFactory.getDriver();
    }

    public HomePage home() {
        if (homePage == null) homePage = new HomePage(driver());
        return homePage;
    }

    public SignupPage authPage() { return authPage; }
    public void setAuthPage(SignupPage page) { this.authPage = page; }

    public TrainSearchPage searchPage() {
        if (searchPage == null) searchPage = new TrainSearchPage(driver());
        return searchPage;
    }
    public void setSearchPage(TrainSearchPage page) { this.searchPage = page; }

    public TrainBookingPage bookingPage() {
        if (bookingPage == null) bookingPage = new TrainBookingPage(driver());
        return bookingPage;
    }
    public void setBookingPage(TrainBookingPage page) { this.bookingPage = page; }

    public TrainRunningStatusPage statusPage() {
        if (statusPage == null) statusPage = new TrainRunningStatusPage(driver());
        return statusPage;
    }
    public void setStatusPage(TrainRunningStatusPage page) { this.statusPage = page; }
}
