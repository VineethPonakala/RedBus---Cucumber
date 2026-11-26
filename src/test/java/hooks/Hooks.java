package hooks;

import context.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import utils.ConfigReader;
import utils.DriverFactory;
import utils.ScreenshotUtils;

/** Runs before and after EVERY scenario (the Cucumber equivalent of BaseTest's @BeforeMethod/@AfterMethod). */
public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {          // injected by PicoContainer
        this.context = context;
    }

    @Before
    public void setUp() {
        DriverFactory.initializeDriver(ConfigReader.getProperty("browser", "chrome"));
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverFactory.getDriver();
        if (scenario.isFailed() && driver != null) {
            try {
                // attach to the HTML report
                byte[] shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(shot, "image/png", "Failure screenshot");
                // also save into the screenshots/ folder, like the Java project does
                ScreenshotUtils.captureScreenshot(driver, scenario.getName().replaceAll("[^A-Za-z0-9-]", "_"));
                java.nio.file.Path dir = java.nio.file.Paths.get("target", "page-source");
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Files.writeString(dir.resolve(scenario.getName().replaceAll("[^A-Za-z0-9-]", "_") + ".html"), driver.getPageSource());
                System.out.println("DIAG " + scenario.getName() + " | URL=" + driver.getCurrentUrl() + " | TITLE=" + driver.getTitle());
            } catch (Exception ignored) {
            }
        }
        DriverFactory.quitDriver();
    }
}
