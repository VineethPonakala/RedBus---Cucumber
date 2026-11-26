package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class WaitUtils {
    private WebDriver driver;
    private WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        int timeout = ConfigReader.getIntProperty("explicitWait", 15);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    public WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisibility(By locator, int timeoutSec) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickability(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public void waitForFrameAndSwitch(By frameLocator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }

    public void click(By locator) {
        try {
            waitForClickability(locator).click();
        } catch (Exception e) {
            // Don't hide the real reason the normal click failed (it was masking the dead-session errors).
            System.err.println("click(" + locator + ") failed, falling back to JS click: " + e.getClass().getSimpleName());
            jsClick(locator);
        }
    }

    public void jsClick(By locator) {
        WebElement element = waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", element);
    }

    public void sendKeys(By locator, String text) {
        WebElement element = waitForVisibility(locator);
        try {
            // Many redBus fields are a visible "trigger" input that only becomes editable after a click.
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
            element.clear();
            element.sendKeys(text);
        } catch (org.openqa.selenium.InvalidElementStateException | org.openqa.selenium.TimeoutException e) {
            // clear() refused: select-all + delete, and as a last resort set the value with JS.
            try {
                element.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
                element.sendKeys(text);
            } catch (org.openqa.selenium.InvalidElementStateException e2) {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].focus(); arguments[0].value=arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));", element, text);
            }
        }
    }

    public boolean isDisplayed(By locator, int timeoutSec) {
        try {
            return waitForVisibility(locator, timeoutSec).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getText(By locator) {
        return waitForVisibility(locator).getText().trim();
    }

    public String getAttribute(By locator, String attributeName) {
        return waitForPresence(locator).getAttribute(attributeName);
    }

    public boolean isDisplayed(By locator) {
        try {
            return waitForVisibility(locator, 5).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEnabled(By locator) {
        try {
            return waitForPresence(locator).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public List<WebElement> getElements(By locator) {
        return driver.findElements(locator);
    }
}
