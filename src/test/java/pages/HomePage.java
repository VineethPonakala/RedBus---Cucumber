package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.ConfigReader;
import utils.WaitUtils;

public class HomePage {
    private WebDriver driver;
    private WaitUtils waitUtils;

    private final By accountDropdown = By.xpath("//button[@aria-label='Account']");
    private final By signInSignUpLink = By.xpath("//button[@aria-label='Sign up']");
    private final By loginButton = By.xpath("//*[(self::button or self::a or self::li or @role='button' or @role='menuitem') and (contains(translate(@aria-label,'LOGIN','login'),'login') or contains(translate(@aria-label,'LOGIN','login'),'log in') or (contains(translate(normalize-space(.),'LOGIN','login'),'login') and string-length(normalize-space(.))<25))]");
    private final By redBusLogo = By.xpath("//a[@aria-label='redBus logo']");
    private final By trainTicketsLink = By.xpath("//a[@aria-label='Train tickets']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.getProperty("baseUrl", "https://www.redbus.in"));
        return this;
    }

    public HomePage openAccountMenu() {
        waitUtils.click(accountDropdown);
        return this;
    }

    public SignupPage clickSignUp() {
        openAccountMenu();
        waitUtils.click(signInSignUpLink);
        return new SignupPage(driver);
    }

    public LoginPage clickLogin() {
        openAccountMenu();
        if (waitUtils.isDisplayed(loginButton, 8)) {
            waitUtils.click(loginButton);
        } else {
            // No separate Login entry: Login and Sign up open the same authentication popup.
            waitUtils.click(signInSignUpLink);
        }
        return new LoginPage(driver);
    }

    public void clickRedBusLogo() {
        waitUtils.click(redBusLogo);
    }

    public TrainSearchPage navigateToTrainTickets() {
        try {
            waitUtils.click(trainTicketsLink);
        } catch (Exception e) {
            driver.get(ConfigReader.getProperty("railUrl", "https://www.redbus.in/railways"));
        }
        return new TrainSearchPage(driver);
    }
}
