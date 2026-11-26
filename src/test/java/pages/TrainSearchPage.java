package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import utils.ConfigReader;
import utils.WaitUtils;

import java.util.List;

public class TrainSearchPage {
    private WebDriver driver;
    private WaitUtils waitUtils;

    // --- locators: id/data-field where known, visible label text as a fallback (CSS classes are hashed and change) ---
    private final By fromStationInput = By.xpath("//input[@id='src-search-input'] | //div[@data-field='src']//input");
    private final By toStationInput = By.xpath("//input[@id='dst-search-input'] | //div[@data-field='dst']//input");
    private final By fromLabel = By.xpath("//*[normalize-space(text())='From']");
    private final By toLabel = By.xpath("//*[normalize-space(text())='To']");
    private final By editableInput = By.xpath("//input[not(@readonly) and not(@disabled) and (not(@type) or @type='text' or @type='search' or @type='tel')]");
    private final By swapButton = By.xpath("//button[contains(@class,'swap')] | //i[contains(@class,'icon-swap') or contains(@class,'swap-btn')] | //div[contains(@class,'swap')] | //*[contains(@aria-label,'wap')] | //*[contains(@class,'Swap')]");
    private final By calendarTrigger = By.xpath("//*[contains(@class,'date') and (@role='button' or self::button)] | //*[normalize-space(text())='Date of Journey']");
    private final By tomorrowButton = By.xpath("//button[normalize-space()='Tomorrow'] | //*[normalize-space(text())='Tomorrow']");
    private final By calendarDays = By.xpath("//div[contains(@class,'Calendar__Day') and not(contains(@class,'disabled'))] | //span[contains(@class,'day') and not(contains(@class,'dis'))]");
    private final By searchTrainsButton = By.xpath("//button[@aria-label='Search Trains' or normalize-space()='Search Trains']");
    private final By stationSuggestions = By.xpath("//div[@role='option'] | //li[@role='option'] | //ul[contains(@class,'suggestion') or contains(@class,'autoFill')]/li | //div[contains(@class,'suggestion')]//li");
    private final By errorMessageText = By.xpath("//div[contains(@class,'error') or contains(@class,'validation-message')] | //span[contains(@class,'error')]");
    private final By pnrStatusLink = By.xpath("//a[contains(@href,'/railways/pnr-status') and .//span[normalize-space()='Check PNR status']]");
    private final By liveTrainStatusLink = By.xpath("//a[contains(@href,'/railways/train-running-status') and .//span[normalize-space()='Live train status']]");

    public TrainSearchPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    public TrainSearchPage open() {
        driver.get(ConfigReader.getProperty("railUrl", "https://www.redbus.in/railways"));
        return this;
    }

    /** Page is loaded when the From/To fields and Search Trains are on screen. Refreshes once if the page came up empty. */
    public boolean isSearchPageLoaded() {
        if (searchControlsVisible()) return true;
        driver.navigate().refresh();
        return searchControlsVisible();
    }

    private boolean searchControlsVisible() {
        boolean fields = waitUtils.isDisplayed(fromStationInput, 10) || waitUtils.isDisplayed(fromLabel, 10);
        return fields && waitUtils.isDisplayed(searchTrainsButton, 10);
    }

    public void enterFromStation(String code) {
        pickStation(fromStationInput, fromLabel, "src", code);
    }

    public void enterToStation(String code) {
        pickStation(toStationInput, toLabel, "dst", code);
    }

    /**
     * The station fields are "trigger" boxes: the editable input only appears after the box is clicked.
     * Click every candidate trigger until an editable input is available, type the code, pick the suggestion.
     */
    private void pickStation(By input, By label, String dataField, String code) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        List<By> triggers = List.of(
                input,
                By.xpath("//div[@data-field='" + dataField + "']"),
                By.xpath("//*[@id='" + dataField + "-search-input']/.."),
                By.xpath("(" + label.toString().replace("By.xpath: ", "") + ")[1]/ancestor::div[1]"),
                label);
        // The input can disappear/re-render between "open" and "type" (seen as a flaky failure on the first station step),
        // so every attempt re-opens the field, looks the input up fresh and types; the last error is reported.
        boolean typed = false;
        String lastError = "no editable input appeared after clicking the field";
        for (int attempt = 0; attempt < 4 && !typed; attempt++) {
            WebElement field = null;
            long end = System.currentTimeMillis() + (attempt == 0 ? 20000 : 8000);
            outer:
            while (System.currentTimeMillis() < end) {
                for (By t : triggers) {
                    try {
                        List<WebElement> els = driver.findElements(t);
                        if (els.isEmpty()) continue;
                        js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", els.get(0));
                    } catch (WebDriverException ignored) { }
                    field = findEditable(input);
                    if (field != null) break outer;
                }
                sleep(300);
            }
            if (field == null) continue;
            try {
                if (attempt < 3) {
                    field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
                    field.sendKeys(code);
                } else {
                    js.executeScript("arguments[0].focus(); arguments[0].value=arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));", field, code);
                }
                typed = true;
            } catch (WebDriverException e) {
                lastError = e.getClass().getSimpleName();
                sleep(500);
            }
        }
        if (!typed) throw new NoSuchElementException("Could not type '" + code + "' into the " + dataField + " station input (" + lastError + ").");
        lastCode.put(dataField, code);
        selectStationSuggestion(code);
    }

    private final java.util.Map<String, String> lastCode = new java.util.HashMap<>();

    public String lastFromCode() { return lastCode.get("src"); }
    public String lastToCode() { return lastCode.get("dst"); }

    /**
     * Click the dropdown row for this station code (rows show e.g. "Mgr Chennai Ctl / Chennai, Tamil Nadu / MAS").
     * Without this the dropdown stays open, covers the date and Search buttons, and nothing is selected.
     */
    private void selectStationSuggestion(String code) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        List<By> candidates = List.of(
                By.xpath("//*[@role='option'][.//*[normalize-space(text())='" + code + "'] or normalize-space(text())='" + code + "']"),
                By.xpath("//li[.//*[normalize-space(text())='" + code + "'] or normalize-space(text())='" + code + "']"),
                By.xpath("//*[normalize-space(text())='" + code + "']"));
        long end = System.currentTimeMillis() + 8000;
        while (System.currentTimeMillis() < end) {
            for (By c : candidates) {
                try {
                    WebElement pick = null;
                    for (WebElement e : driver.findElements(c)) if (e.isDisplayed()) pick = e;   // last visible match
                    if (pick != null) {
                        js.executeScript("arguments[0].click();", pick);
                        sleep(400);
                        return;
                    }
                } catch (WebDriverException ignored) { }
            }
            sleep(250);
        }
        selectFirstSuggestion();
    }

    /** The known input if it is editable, otherwise any visible editable text input that the click revealed. */
    private WebElement findEditable(By preferred) {
        try {
            for (WebElement e : driver.findElements(preferred)) {
                if (e.isDisplayed() && e.isEnabled() && e.getAttribute("readonly") == null) return e;
            }
            for (WebElement e : driver.findElements(editableInput)) {
                if (e.isDisplayed() && e.isEnabled()) return e;
            }
        } catch (WebDriverException ignored) { }
        return null;
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
    }

    /** Last resort when the typed UI flow is unavailable: open the same results page redRail links to for popular routes. */
    public void openSearchResultsDirect(String fromCode, String toCode) {
        java.util.Map<String, String> names = java.util.Map.of("MAS", "Chennai", "SBC", "Bangalore", "CBE", "Coimbatore",
                "MDU", "Madurai", "MYS", "Mysuru", "PUNE", "Pune", "CSMT", "Mumbai");
        driver.get("https://www.redbus.in/railways/search?src=" + fromCode + "&dst=" + toCode
                + "&srcName=" + names.getOrDefault(fromCode, fromCode) + "&dstName=" + names.getOrDefault(toCode, toCode));
    }

    public void selectFirstSuggestion() {
        try {
            // Wait for the autocomplete list to render (it was previously read instantly and missed).
            waitUtils.waitForVisibility(stationSuggestions, 4);
            waitUtils.waitForClickability(stationSuggestions).click();
        } catch (Exception ignored) {
            // No suggestion list appeared; leave typed value as is.
        }
    }

    public String getFromStationValue() {
        return pollFieldText(fromStationInput, fromLabel);
    }

    public String getToStationValue() {
        return pollFieldText(toStationInput, toLabel);
    }

    /** The field text updates a moment after a station is picked, so wait up to 6s for it to be non-empty. */
    private String pollFieldText(By input, By label) {
        String v = "";
        long end = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < end) {
            v = fieldText(input, label);
            if (!v.isBlank()) return v;
            sleep(400);
        }
        return v;
    }

    /** "To Bengaluru City - SBC" -> "Bengaluru City - SBC"; drops the label and any open suggestion panel. */
    private static String cleanFieldText(String raw) {
        String t = raw.replace('\n', ' ').trim();
        int cut = t.indexOf("Use arrow keys");
        if (cut >= 0) t = t.substring(0, cut).trim();
        if (t.startsWith("From ")) t = t.substring(5);
        else if (t.startsWith("To ")) t = t.substring(3);
        else if (t.equals("From") || t.equals("To")) t = "";
        return t.trim();
    }

    /** Selected station is shown either in the input's value or as plain text inside the field box. */
    private String fieldText(By input, By label) {
        try {
            for (WebElement e : driver.findElements(input)) {
                String v = e.getAttribute("value");
                if (v != null && !v.isBlank()) return v.trim();
            }
            List<WebElement> l = driver.findElements(label);
            if (!l.isEmpty()) {
                Object t = ((JavascriptExecutor) driver).executeScript(
                        "var p=arguments[0].closest('div[data-field]')||arguments[0].parentElement.parentElement;return p?p.innerText:'';", l.get(0));
                if (t != null) return cleanFieldText(t.toString());
            }
        } catch (WebDriverException ignored) { }
        return "";
    }

    /**
     * The swap icon has no stable id. Try the likely candidates one by one and keep the one that really
     * exchanges the From and To values (a wrong click would only open a station dropdown).
     */
    public void clickSwapStations() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String low = "translate(%s,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')";
        List<By> candidates = List.of(
                By.xpath("//*[contains(" + String.format(low, "@aria-label") + ",'swap') or contains(" + String.format(low, "@title") + ",'swap') or contains(" + String.format(low, "@alt") + ",'swap')]"),
                By.xpath("//*[contains(" + String.format(low, "@class") + ",'swap')]"),
                By.xpath("//*[contains(" + String.format(low, "@id") + ",'swap')]"),
                By.xpath("(//*[normalize-space(text())='From']/following::*[self::button or self::img or self::*[name()='svg'] or @role='button'])[1]"),
                swapButton);
        String oldFrom = fieldText(fromStationInput, fromLabel);
        String oldTo = fieldText(toStationInput, toLabel);
        for (By c : candidates) {
            List<WebElement> els;
            try { els = driver.findElements(c); } catch (WebDriverException e) { continue; }
            for (WebElement el : els) {
                try {
                    if (!el.isDisplayed()) continue;
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", el);
                } catch (WebDriverException e) { continue; }
                sleep(800);
                try { new org.openqa.selenium.interactions.Actions(driver).sendKeys(Keys.ESCAPE).perform(); } catch (WebDriverException ignored) { }
                sleep(300);
                if (!oldTo.isBlank() && fieldText(fromStationInput, fromLabel).equals(oldTo)) return;
            }
        }
    }

    /** @return true if a date was actually picked (no more silently swallowed failures). */
    public boolean selectJourneyDate() {
        try {
            if (waitUtils.isDisplayed(tomorrowButton)) {
                waitUtils.click(tomorrowButton);
                return true;
            }
            waitUtils.click(calendarTrigger);
            List<WebElement> days = driver.findElements(calendarDays);
            if (days.size() > 1) {
                days.get(Math.min(2, days.size() - 1)).click();
                return true;
            }
        } catch (Exception e) {
            System.err.println("selectJourneyDate failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Reloads the current results page for a journey date N days from today (IST). Tatkal opens only the day before
     * travel, so a date a few days out shows general-quota availability and never Tatkal (TQ).
     */
    public void openResultsForDaysAhead(int days) {
        String doj = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")).plusDays(days)
                .format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        String url = driver.getCurrentUrl();
        String target = url.contains("doj=") ? url.replaceAll("doj=\\d{8}", "doj=" + doj)
                : url + (url.contains("?") ? "&" : "?") + "doj=" + doj;
        driver.get(target);
    }

    public TrainBookingPage clickSearchTrains() {
        waitUtils.click(searchTrainsButton);
        return new TrainBookingPage(driver);
    }

    public String getValidationErrorMessage() {
        return waitUtils.isDisplayed(errorMessageText) ? waitUtils.getText(errorMessageText) : "";
    }

    public void navigateToPnrStatus() {
        waitUtils.click(pnrStatusLink);
    }

    public TrainRunningStatusPage navigateToLiveTrainStatus() {
        try {
            waitUtils.click(liveTrainStatusLink);
        } catch (Exception e) {
            driver.get(ConfigReader.getProperty("liveStatusUrl", "https://www.redbus.in/rails/live-train-status"));
        }
        return new TrainRunningStatusPage(driver);
    }
}
