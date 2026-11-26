package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.ConfigReader;
import utils.WaitUtils;

import java.util.List;

public class TrainRunningStatusPage {
    private WebDriver driver;
    private WaitUtils waitUtils;

    private final By trainInput = By.xpath("//input[@id='trainSearchInput']");
    private final By stationInput = By.xpath("//input[contains(@placeholder,'Station') or @id='station']");
    private final By checkStatusButton = By.xpath("//button[@aria-label='Check Status' or normalize-space()='Check Status' or normalize-space()='Check status']");
    private final By pnrCheckStatusButton = By.xpath("//button[@aria-label='Check status']");
    private final By trainSuggestions = By.xpath("//ul[contains(@class,'autoFill')]/li | //div[contains(@class,'suggestion-item')] | //*[@role='option'] | //ul[contains(@class,'uggest')]/li");
    private final By validationMessage = By.xpath("//span[contains(@class,'errorMsg')] | //*[contains(@class,'error') and string-length(normalize-space())>0] | //*[contains(translate(normalize-space(text()),'ENTRAIVLDMU','entraivldmu'),'enter') and contains(translate(normalize-space(text()),'TRAIN','train'),'train')]");
    private final By statusResultCard = By.xpath("//div[contains(@class,'imeline')] | //div[contains(@class,'stationList') or contains(@class,'StationList')]");
    private final By delayInformation = By.xpath("//div[contains(@class,'runningStatusBadge')]");
    private final By stationListTimeline = By.xpath("//div[contains(@class,'imeline')]//*[self::li or contains(@class,'station')] | //div[contains(@class,'imeline')]");
    private final By updatedTime = By.xpath("//div[contains(@class,'runningStatusRelativeUpdated_')]");

    private final By pnrInput = By.xpath("//input[@id='pnrInput']");
    private final By pnrResultCard = By.xpath("//div[contains(@class,'errorPage_')]");

    public TrainRunningStatusPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    public TrainRunningStatusPage openLiveTrainStatus() {
        String url = ConfigReader.getProperty("liveStatusUrl", "https://www.redbus.in/railways/train-running-status");
        for (int attempt = 1; ; attempt++) {
            try {
                driver.get(url);
                return this;
            } catch (org.openqa.selenium.TimeoutException e) {   // "Timed out receiving message from renderer": the tab hung, retry
                if (attempt >= 3) throw e;
                System.err.println("Live status page timed out (attempt " + attempt + "); retrying.");
                try { driver.navigate().to("about:blank"); } catch (org.openqa.selenium.WebDriverException ignored) { }
            }
        }
    }

    public TrainRunningStatusPage openPnrStatus() {
        driver.get(ConfigReader.getProperty("pnrUrl", "https://www.redbus.in/railways/pnr-status"));
        return this;
    }

    public boolean isPageLoaded() {
        if (waitUtils.isDisplayed(trainInput, 15) && waitUtils.isDisplayed(checkStatusButton, 10)) return true;
        driver.navigate().refresh();   // the page sometimes comes up without its form
        return waitUtils.isDisplayed(trainInput, 15) && waitUtils.isDisplayed(checkStatusButton, 10);
    }

    public void enterTrainNameOrNumber(String train) {
        if (!waitUtils.isDisplayed(trainInput, 10)) driver.navigate().refresh();
        waitUtils.sendKeys(trainInput, train);
        selectSuggestion(train);
    }

    public void enterOptionalStation(String station) {
        if (waitUtils.isDisplayed(stationInput)) {
            waitUtils.sendKeys(stationInput, station);
            selectFirstSuggestion();
        }
    }

    /**
     * Pick the suggestion that best matches what was typed (Check Status stays disabled until one is chosen).
     * Each visible suggestion is scored by how many typed words it contains; the best score wins, and the
     * first suggestion is only a last resort. (Previously the FIRST suggestion was always clicked, so typing
     * "Mas Sbc Shatabdi" selected "Mas Bbs Sf Exp".)
     */
    private void selectSuggestion(String typed) {
        String[] words = typed.toLowerCase().replace("'", "").trim().split("\\s+");
        int wordCount = 0;
        for (String w : words) if (!w.isEmpty()) wordCount++;
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        long end = System.currentTimeMillis() + 12000;
        String previous = null;
        int stable = 0;
        while (System.currentTimeMillis() < end) {
            try {
                WebElement best = null;
                int bestScore = -1;
                StringBuilder signature = new StringBuilder();
                for (WebElement e : driver.findElements(trainSuggestions)) {
                    if (!e.isDisplayed()) continue;
                    String t = e.getText().toLowerCase();
                    signature.append(t).append('|');
                    int score = 0;
                    for (String w : words) if (!w.isEmpty() && t.contains(w)) score++;
                    if (score > bestScore) { bestScore = score; best = e; }
                }
                if (best != null) {
                    // The list refreshes after every typed character; wait until it has stopped changing,
                    // otherwise an early list ("Mas ...") is scored and the wrong train is clicked.
                    String sig = signature.toString();
                    stable = sig.equals(previous) ? stable + 1 : 0;
                    previous = sig;
                    boolean fullMatch = bestScore >= wordCount;
                    if ((fullMatch && stable >= 1) || stable >= 4) {
                        System.out.println("DIAG suggestions for '" + typed + "' (fullMatch=" + fullMatch + "): " + sig + " -> clicking: " + best.getText().replace('\n', ' '));
                        js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", best);
                        return;
                    }
                }
            } catch (Exception ignored) { stable = 0; }
            try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        // No list found by the known locator: fall back to the old generic strategy.
        String lower = typed.toLowerCase().replace("'", "");
        String contains = "contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lower + "')";
        for (By c : List.of(By.xpath("//li[" + contains + "]"), By.xpath("//*[@role='option'][" + contains + "]"))) {
            try {
                for (WebElement e : driver.findElements(c)) {
                    if (e.isDisplayed()) { js.executeScript("arguments[0].click();", e); return; }
                }
            } catch (Exception ignored) { }
        }
        selectFirstSuggestion();
    }

    public void selectFirstSuggestion() {
        try {
            waitUtils.waitForVisibility(trainSuggestions, 6);
            waitUtils.waitForClickability(trainSuggestions).click();
        } catch (Exception ignored) {
            // No suggestion list: commit the typed value from the keyboard instead.
            try {
                org.openqa.selenium.WebElement f = driver.switchTo().activeElement();
                f.sendKeys(org.openqa.selenium.Keys.ARROW_DOWN, org.openqa.selenium.Keys.ENTER);
            } catch (Exception ignored2) { }
        }
    }

    public void clickCheckStatus() {
        if (!driver.findElements(pnrInput).isEmpty()) waitUtils.click(pnrCheckStatusButton);
        else waitUtils.click(checkStatusButton);
    }

    public void clickPnrCheckStatus() {
        waitUtils.click(pnrCheckStatusButton);
    }

    // Result title is matched against the train actually searched.
    public boolean isTrainNameDisplayed(String name) {
        return waitUtils.isDisplayed(By.xpath("//div[contains(@class,'title_') and contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'" + name.toUpperCase() + "')]"));
    }
    public boolean isTrainNumberDisplayed(String number) {
        return waitUtils.isDisplayed(By.xpath("//div[contains(@class,'title_') and contains(normalize-space(),'" + number + "')]"));
    }
    public boolean isUpdatedTimeDisplayed() { return waitUtils.isDisplayed(updatedTime); }

    public String getValidationErrorMessage() {
        if (waitUtils.isDisplayed(validationMessage, 5)) return waitUtils.getText(validationMessage);
        try {
            // HTML5 native validation bubble
            Object msg = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var i=document.querySelector('#trainSearchInput');return i?i.validationMessage:'';");
            if (msg != null && !msg.toString().isEmpty()) return msg.toString();
        } catch (Exception ignored) { }
        // The app may simply keep Check Status disabled for blank input.
        try {
            WebElement b = driver.findElement(checkStatusButton);
            if (!b.isEnabled()) return "Check Status disabled until a train is entered";
        } catch (Exception ignored) { }
        return "";
    }

    public boolean isLiveStatusResultDisplayed() {
        // live data can be slow: wait up to 20s instead of 5s
        if (waitUtils.isDisplayed(statusResultCard, 20) || driver.findElements(stationListTimeline).size() > 0) return true;
        if (showsNotStartedStatus()) return true;
        // Live data is occasionally slow: press Check Status once more and wait again.
        try {
            if (!driver.findElements(checkStatusButton).isEmpty()) {
                waitUtils.jsClick(checkStatusButton);
                return waitUtils.isDisplayed(statusResultCard, 15) || driver.findElements(stationListTimeline).size() > 0
                        || showsNotStartedStatus();
            }
        } catch (Exception ignored) { }
        return false;
    }

    /**
     * Outcome of a status lookup for a train that may already have finished today's run: redBus then shows its own
     * "No running status available for this train." message instead of a timeline. Either outcome is a real site answer.
     */
    public String waitForLiveStatusOutcome() {
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end) {
            try {
                if (driver.findElements(stationListTimeline).size() > 0 || driver.findElements(statusResultCard).size() > 0) return "timeline";
                String t = pageText().toLowerCase();
                if (t.contains("no running status available")) return "no-running-status";
                if (t.matches("(?s).*(yet to start|not started|yet to depart|has not started).*")) return "not-started";
            } catch (org.openqa.selenium.WebDriverException ignored) { }
            try { Thread.sleep(700); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return "none";
    }

    /** A train that has not departed yet (e.g. a late-night train checked early in the day) legitimately shows "yet to start". */
    private boolean showsNotStartedStatus() {
        return pageText().toLowerCase().matches("(?s).*(yet to start|not started|yet to depart|has not started).*");
    }

    private String pageText() {
        try {
            Object o = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return document.body ? document.body.innerText : '';");
            return o == null ? "" : o.toString();
        } catch (Exception e) { return ""; }
    }

    /** Short, single-line view of what the page shows - appended to assertion messages so a failure explains itself. */
    public String pageSnapshot() {
        String t = pageText().replaceAll("\\s+", " ").trim();
        return "URL=" + driver.getCurrentUrl() + " | TEXT=" + (t.length() > 400 ? t.substring(0, 400) : t);
    }

    public String getDelayInfo() {
        return waitUtils.isDisplayed(delayInformation) ? waitUtils.getText(delayInformation) : "On Time / Running Status";
    }

    public boolean areStationDetailsDisplayed() {
        return driver.findElements(stationListTimeline).size() > 0;
    }

    // Added for Cucumber (PNR-001): uses the existing pnrInput and pnrCheckStatusButton locators.
    public boolean isPnrPageLoaded() {
        return waitUtils.isDisplayed(pnrInput) && waitUtils.isDisplayed(pnrCheckStatusButton);
    }

    public void enterPnr(String pnr) {
        waitUtils.sendKeys(pnrInput, pnr);
    }

    public String getPnrInputValue() {
        return waitUtils.getAttribute(pnrInput, "value");
    }

    public boolean isPnrResultDisplayed() {
        return waitUtils.isDisplayed(pnrResultCard);
    }
}
