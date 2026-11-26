package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class DriverFactory {
    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public static WebDriver initializeDriver(String browser) {
        if (browser == null || browser.trim().isEmpty()) {
            browser = ConfigReader.getProperty("browser", "chrome");
        }

        boolean headless = ConfigReader.getBooleanProperty("headless", false);
        WebDriver driver;

        switch (browser.toLowerCase().trim()) {
            case "firefox":
                FirefoxOptions fo = new FirefoxOptions();
                if (headless) fo.addArguments("-headless");
                fo.addPreference("dom.webnotifications.enabled", false);
                driver = new FirefoxDriver(fo);
                break;

            case "edge":
                EdgeOptions eo = new EdgeOptions();
                if (headless) eo.addArguments("--headless=new");
                eo.addArguments("--disable-notifications", "--start-maximized");
                driver = new EdgeDriver(eo);
                break;

            case "chrome":
            default:
                ChromeOptions co = new ChromeOptions();
                if (headless) co.addArguments("--headless=new");
                co.addArguments("--start-maximized", "--disable-notifications", "--disable-geolocation", "--disable-popup-blocking", "--remote-allow-origins=*", "--disable-dev-shm-usage", "--no-first-run", "--no-default-browser-check", "--disable-search-engine-choice-screen");
                // Optional: reuse a Chrome profile that is already logged in to redBus (needed for the passenger page).
                String profileDir = ConfigReader.getProperty("chromeProfileDir", "").trim();
                if (!profileDir.isEmpty()) {
                    co.addArguments("--user-data-dir=" + profileDir);
                }
                Map<String, Object> prefs = new HashMap<>();
                prefs.put("profile.default_content_setting_values.notifications", 2);
                prefs.put("profile.default_content_setting_values.geolocation", 2);
                co.setExperimentalOption("prefs", prefs);
                driver = new ChromeDriver(co);
                break;
        }

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getIntProperty("pageLoadTimeout", 30)));
        driver.manage().window().maximize();

        tlDriver.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    public static void quitDriver() {
        WebDriver driver = tlDriver.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                tlDriver.remove();
            }
        }
    }
}
