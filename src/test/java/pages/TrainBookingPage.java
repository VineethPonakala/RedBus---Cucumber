package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

import java.util.List;

public class TrainBookingPage {
    private WebDriver driver;
    private WaitUtils waitUtils;

    private final By trainCards = By.xpath("//*[contains(@class,'trainList') or contains(@class,'trainResults')]");
    private final By selectTrainButton = By.xpath("//button[contains(.,'View') or contains(.,'Select') or contains(.,'Available')]");
    private final By classOption = By.xpath("//*[self::button or @role='button'][contains(.,'3A') or contains(.,'Sleeper') or contains(.,'AC')]");
    private final By boardingStation = By.xpath("//*[contains(@class,'boarding') or contains(.,'Boarding station')]");
    private final By seatOption = By.xpath("//*[contains(.,'No Pref') or contains(.,'Lower') or contains(.,'Upper') or contains(.,'Available')]");
    private final By passengerName = By.xpath("//label[normalize-space()='Name']/following-sibling::input");
    private final By passengerAge = By.xpath("//label[normalize-space()='Age']/following-sibling::input");
    private final By genderGroup = By.xpath("//div[@role='radiogroup'][.//span[normalize-space()='Male']]");
    private final By addPassengerButton = By.xpath("//button[@aria-label='Add to passengers list']");
    private final By departureTime = By.xpath("//span[contains(@class,'departure-time')] | //div[contains(@class,'dept-time')] | //*[string-length(normalize-space(text()))=5 and contains(text(),':')]");
    private final By arrivalTime = By.xpath("//span[contains(@class,'arrival-time')] | //div[contains(@class,'arr-time')] | //*[string-length(normalize-space(text()))=5 and contains(text(),':')]");
    private final By classBoxes = By.xpath("//div[@role='button'][contains(@aria-label,'Class:')] | //div[contains(@class,'class_container') or contains(@class,'coach_type') or contains(@class,'class-item')] | //*[normalize-space(text())='SL' or normalize-space(text())='3A' or normalize-space(text())='2A' or normalize-space(text())='1A' or normalize-space(text())='CC' or normalize-space(text())='2S' or normalize-space(text())='3E']/ancestor::*[self::div or self::button][1]");
    private final By seatAvailabilityBadge = By.xpath("//span[contains(@class,'avail_status') or contains(@class,'status')] | //div[contains(@class,'avail_count')] | //*[contains(translate(text(),'availbewtrc','AVAILBEWTRC'),'AVAILABLE') or starts-with(normalize-space(text()),'WL') or starts-with(normalize-space(text()),'RAC')]");
    private final By fareAmount = By.xpath("//span[contains(@class,'fare') or contains(@class,'price')] | //div[contains(@class,'ticket_price')] | //*[contains(text(),'\u20b9')]");
    private final By bookButton = By.xpath("//button[contains(@class,'book-btn') or contains(text(),'Book') or contains(text(),'Select')] | //button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'book') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'continue')]");
    private final By freeCancellationBadge = By.xpath("//span[contains(text(),'Free Cancellation')] | //div[contains(@class,'free_cancellation')]");

    private final By passengerSection = By.xpath("//h3[normalize-space()='Select passengers']");
    private final By contactEmailInput = By.xpath("//input[@id='email']");
    private final By contactPhoneInput = By.xpath("//input[@id='phoneNumber']");
    private final By proceedToPaymentButton = By.xpath("//button[starts-with(@aria-label,'Continue, Amount')]");
    private final By payButton = By.xpath("//button[@aria-label='Pay']");
    private final By bookingConfirmation = By.xpath("//*[contains(.,'PNR') or contains(.,'Booking Confirmed')]");
    private final By validationError = By.xpath("//div[contains(@class,'error') or contains(@class,'validation-error')] | //span[contains(@class,'error')] | //*[contains(@class,'rror')][string-length(normalize-space())>0] | //*[contains(translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'required') or contains(translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'valid') or contains(translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'enter ')][string-length(normalize-space())<80]");

    public TrainBookingPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    /** Results are on screen when train cards exist, or the page shows times, fares and classes (class names are hashed). */
    public boolean areTrainResultsDisplayed() {
        long end = System.currentTimeMillis() + 25000;
        while (System.currentTimeMillis() < end) {
            try {
                if (!driver.findElements(trainCards).isEmpty() && driver.findElements(trainCards).get(0).isDisplayed()) return true;
                Object ok = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "var t=document.body.innerText||'';"
                        + "return /\\d{1,2}:\\d{2}/.test(t) && t.indexOf('\u20b9')>=0 && /(\\bSL\\b|\\b3A\\b|\\b2A\\b|\\b1A\\b|\\bCC\\b|\\b2S\\b|\\b3E\\b)/.test(t);");
                if (Boolean.TRUE.equals(ok)) return true;
            } catch (Exception ignored) { }
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return false;
    }

    public int getTrainCardsCount() {
        return driver.findElements(trainCards).size();
    }

    public boolean areScheduleDetailsDisplayed() {
        return (waitUtils.isDisplayed(departureTime, 5) && waitUtils.isDisplayed(arrivalTime, 5))
                || pageTextMatches("\\d{1,2}:\\d{2}[\\s\\S]*\\d{1,2}:\\d{2}", 10);
    }

    public boolean areTravelClassesDisplayed() {
        return driver.findElements(classBoxes).size() > 0
                || pageTextMatches("(\\bSL\\b|\\b3A\\b|\\b2A\\b|\\b1A\\b|\\bCC\\b|\\b2S\\b|\\b3E\\b)", 10);
    }

    /** Click a class card ("Class: SL, Availability:Available 12, Fare:240"); prefer one with seats available. */
    public void selectFirstAvailableClass() {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        By available = By.xpath("//div[@role='button'][contains(@aria-label,'Class:') and contains(@aria-label,'Availability:Available')]");
        By anyClass = By.xpath("//div[@role='button'][contains(@aria-label,'Class:')]");
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end) {
            try {
                List<WebElement> cards = driver.findElements(available);
                if (cards.isEmpty()) cards = driver.findElements(anyClass);
                if (cards.isEmpty()) cards = driver.findElements(classBoxes);
                if (!cards.isEmpty()) {
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", cards.get(0));
                    return;
                }
            } catch (org.openqa.selenium.WebDriverException ignored) { }
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
    }

    /**
     * Booking flow: open the result card of one specific train (by train number, e.g. 22625 or 12639) and click
     * one of ITS class cards, preferring a class that has seats available. The results list is scrolled until
     * the train is found. Replaces the old "first card on the page" selection, which picked 22601 Mas Snsi Sf Exp
     * and ended on a "Something went wrong" page.
     */
    public void selectAvailableClassOfTrain(String trainNumber) {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        lastTrainNumber = trainNumber;
        By trainLink = By.xpath("//*[self::a or self::span or self::div][normalize-space(text())='" + trainNumber + "']");
        By classCard = By.xpath(".//div[@role='button'][contains(@aria-label,'Class:')]");
        long end = System.currentTimeMillis() + 40000;
        while (System.currentTimeMillis() < end) {
            try {
                WebElement best = null;
                int bestRank = -1;
                for (WebElement link : driver.findElements(trainLink)) {
                    // nearest ancestor that holds this train's class cards = the train's result card
                    List<WebElement> holders = link.findElements(By.xpath("ancestor::div[.//div[@role='button'][contains(@aria-label,'Class:')]][1]"));
                    if (holders.isEmpty()) continue;
                    if (!runsAllWeek(holders.get(0).getText())) {
                        throw new org.openqa.selenium.NoSuchElementException("Train " + trainNumber + " does not run on all 7 days - only daily trains are booked.");
                    }
                    for (WebElement card : holders.get(0).findElements(classCard)) {
                        int rank = classRank(card.getAttribute("aria-label"));
                        if (rank > bestRank) { bestRank = rank; best = card; }
                    }
                }
                if (best != null && bestRank == 3) { clickCard(best); return; }          // seats available
                boolean atBottom = Boolean.TRUE.equals(js.executeScript(
                        "return (window.innerHeight + window.scrollY) >= document.body.scrollHeight - 5;"));
                // After scrolling to the bottom, take the best bookable class (RAC/WL), then any class.
                if (best != null && atBottom) { clickCard(best); return; }
                js.executeScript("window.scrollBy(0, 700);");
            } catch (org.openqa.selenium.WebDriverException ignored) { }
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        throw new org.openqa.selenium.NoSuchElementException("Train " + trainNumber + " (or a class card on it) was not found in the search results.");
    }

    /** Fails fast if the opened booking sheet is on the Tatkal / Premium Tatkal quota (e.g. "Available 143 CC · TQ"). */
    public void assertNotTatkalQuota() {
        String text = "";
        try {
            Object o = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var d=document.querySelector('[role=dialog]');return (d?d.innerText:document.body.innerText)||'';");
            text = o == null ? "" : o.toString().replaceAll("\\s+", " ");
        } catch (org.openqa.selenium.WebDriverException ignored) { }
        if (text.matches("(?is).*\\u00b7\\s*(TQ|PT)\\b.*") || text.toLowerCase().contains("tatkal quota")) {
            throw new AssertionError("Tatkal quota was selected - Tatkal tickets must not be booked. Use a journey date further out "
                    + "(config 'journeyDaysAhead'). Sheet: " + (text.length() > 300 ? text.substring(0, 300) : text));
        }
    }

    /**
     * True unless the train's result card lists running days that are not all seven. Cards that show no running-day
     * information are accepted (the feature file only lists trains that run daily).
     */
    private static boolean runsAllWeek(String cardText) {
        if (cardText == null) return true;
        String t = cardText.toLowerCase();
        if (t.contains("daily") || t.contains("all days")) return true;
        String[] days = {"mon", "tue", "wed", "thu", "fri", "sat", "sun"};
        int found = 0;
        for (String d : days) if (t.matches("(?s).*\\b" + d + "\\b.*")) found++;
        return found == 0 || found == 7;
    }

    /** 3 = seats available, 2 = RAC, 1 = waiting list / unknown, 0 = cannot be booked (regret, departed, ...). */
    private static int classRank(String label) {
        if (label == null) return 0;
        String l = label.toLowerCase();
        if (l.contains("regret") || l.contains("not available") || l.contains("departed") || l.contains("cancel")) return 0;
        if (l.contains("availability:available")) return 3;
        if (l.contains("availability:rac")) return 2;
        return 1;
    }

    /** Real click first (fires the same pointer events as a user); JS click only if the native click is refused. */
    private void clickCard(WebElement card) {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", card);
        try {
            card.click();
        } catch (org.openqa.selenium.WebDriverException e) {
            js.executeScript("arguments[0].click();", card);
        }
    }

    public String getSeatAvailabilityStatus() {
        return waitUtils.isDisplayed(seatAvailabilityBadge) ? waitUtils.getText(seatAvailabilityBadge) : "Available/WL";
    }

    public String getFare() {
        return waitUtils.isDisplayed(fareAmount) ? waitUtils.getText(fareAmount) : "";
    }

    // Added for Cucumber: real checks (getSeatAvailabilityStatus()/getFare() fall back to a default text).
    public boolean isSeatAvailabilityDisplayed() {
        return waitUtils.isDisplayed(seatAvailabilityBadge, 5)
                || pageTextMatches("(AVL|AVAILABLE|\\bWL\\s?\\d|\\bRAC\\b|REGRET|TRAIN DEPARTED|NOT AVAILABLE|CURR_AVBL)", 10);
    }
    public boolean isFareDisplayed() {
        return waitUtils.isDisplayed(fareAmount, 5) || pageTextMatches("(\\u20b9|\\bRS\\.?\\s?\\d)", 10);
    }

    /** True when the page's visible text matches the (case-insensitive) pattern within the timeout; text is split across nodes, so XPath on text() is unreliable. */
    private boolean pageTextMatches(String regex, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            try {
                Object ok = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "return new RegExp(arguments[0],'i').test(document.body.innerText||'');", regex);
                if (Boolean.TRUE.equals(ok)) return true;
            } catch (Exception ignored) { }
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return false;
    }

    public boolean isFreeCancellationAvailable() {
        return waitUtils.isDisplayed(freeCancellationBadge);
    }

    private String lastTrainNumber;

    /**
     * After a class is chosen the "redRail Confirm" sheet opens; its "Add passengers" button opens the passenger form.
     * The label match is case-insensitive and works on aria-label or visible text, on button or role=button.
     * If the sheet never opens, the class card is clicked once more (the first click can be swallowed while the
     * list is still re-rendering) before failing. The failure message lists what WAS on screen.
     */
    public void clickBookSeat() {
        if (tryClickAddPassengers(10000)) return;
        if (lastTrainNumber != null) {
            for (int retry = 0; retry < 2; retry++) {
                try { selectAvailableClassOfTrain(lastTrainNumber); } catch (org.openqa.selenium.WebDriverException ignored) { }
                if (tryClickAddPassengers(8000)) return;
            }
        }
        if (describeVisibleControls().contains("Book Another Train")) {
            throw new org.openqa.selenium.NoSuchElementException("redBus showed its 'Book Another Train' sheet: the chosen class of train "
                    + lastTrainNumber + " cannot be booked right now. Visible controls: [" + describeVisibleControls() + "]");
        }
        String login = isLoginRequired() ? " A login / OTP popup is showing - set 'chromeProfileDir' to a logged-in Chrome profile." : "";
        throw new org.openqa.selenium.NoSuchElementException(
                "The 'Add passengers' button did not appear after selecting a class." + login
                        + " Visible controls: [" + describeVisibleControls() + "]");
    }

    private boolean tryClickAddPassengers(long millis) {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        String low = "translate(%s,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')";
        By addPassengers = By.xpath("//*[self::button or @role='button'][contains(" + String.format(low, "@aria-label") + ",'add passenger')"
                + " or contains(" + String.format(low, "normalize-space(.)") + ",'add passenger')]");
        // redBus now opens the "train booking" sheet (Boarding Station, IRCTC Username, "Add to passengers list",
        // "Continue, Amount ...") straight after a class is picked; the separate "Add passengers" button is gone.
        By formOpen = By.xpath("//*[@role='button' or self::button][starts-with(normalize-space(@aria-label),'Boarding Station')"
                + " or starts-with(normalize-space(.),'Boarding Station')"
                + " or normalize-space(@aria-label)='Add to passengers list' or normalize-space(.)='Add to passengers list'"
                + " or starts-with(@aria-label,'Continue, Amount')]");
        long end = System.currentTimeMillis() + millis;
        while (System.currentTimeMillis() < end) {
            try {
                for (WebElement b : driver.findElements(addPassengers)) {
                    if (b.isDisplayed() && b.isEnabled()) {
                        js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", b);
                        return true;
                    }
                }
                for (WebElement f : driver.findElements(formOpen)) {
                    if (f.isDisplayed()) return true;     // passenger form is already open
                }
            } catch (org.openqa.selenium.WebDriverException ignored) { }
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return false;
    }

    /** Last 25 visible buttons / dialogs - the confirm sheet is rendered last, so it ends up in this list. */
    private String describeVisibleControls() {
        try {
            Object o = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var out=[];document.querySelectorAll('button,[role=button],[role=dialog]').forEach(function(e){"
                    + "var r=e.getBoundingClientRect();if(r.width>0&&r.height>0){"
                    + "var t=(e.getAttribute('aria-label')||e.innerText||'').replace(/\\s+/g,' ').trim().substring(0,60);"
                    + "if(t)out.push(e.tagName.toLowerCase()+(e.getAttribute('role')?'['+e.getAttribute('role')+']':'')+':'+t);}});"
                    + "return out.slice(-25).join(' | ');");
            return o == null ? "" : o.toString();
        } catch (Exception e) {
            return "could not read page: " + e.getClass().getSimpleName();
        }
    }

    public boolean isSelectTrainButtonDisplayed() { return waitUtils.isDisplayed(selectTrainButton); }
    public boolean isClassOptionDisplayed() { return waitUtils.isDisplayed(classOption); }
    public boolean isBoardingStationDisplayed() { return waitUtils.isDisplayed(boardingStation); }
    public boolean isSeatOptionDisplayed() { return waitUtils.isDisplayed(seatOption); }
    public boolean isPassengerNameDisplayed() { return waitUtils.isDisplayed(passengerName); }
    public boolean isPassengerAgeDisplayed() { return waitUtils.isDisplayed(passengerAge); }
    public boolean isGenderGroupDisplayed() { return waitUtils.isDisplayed(genderGroup); }
    public boolean isAddPassengerButtonDisplayed() { return waitUtils.isDisplayed(addPassengerButton); }
    public boolean isPayButtonDisplayed() { return waitUtils.isDisplayed(payButton); }
    public boolean isBookingConfirmationDisplayed() { return waitUtils.isDisplayed(bookingConfirmation); }

    /** The passenger form is open when its heading, or the Name/Age inputs, or the heading text itself is on the page. */
    public boolean isPassengerSectionDisplayed() {
        if (waitUtils.isDisplayed(passengerSection, 20)) return true;
        if (waitUtils.isDisplayed(passengerName, 3) || waitUtils.isDisplayed(passengerAge, 3)) return true;
        return pageTextMatches("select passengers|passenger details|add passenger|add to passengers list|irctc username", 5);
    }

    /**
     * True when redBus is asking the user to log in instead of opening the passenger form
     * (a mobile-number / OTP / Login-or-Signup popup is on screen).
     */
    public boolean isLoginRequired() {
        return pageTextMatches("(log\\s?in|sign\\s?in|sign\\s?up)[\\s\\S]{0,200}(mobile|phone|otp)|enter (your )?mobile", 3);
    }

    public void enterContactDetails(String email, String phone) {
        if (waitUtils.isDisplayed(contactEmailInput)) waitUtils.sendKeys(contactEmailInput, email);
        if (waitUtils.isDisplayed(contactPhoneInput)) waitUtils.sendKeys(contactPhoneInput, phone);
    }

    public void enterPassengerDetails(String name, String age, String gender) {
        waitUtils.sendKeys(passengerName, name);
        waitUtils.sendKeys(passengerAge, age);
        // NOTE: gender option locator is inside the supplied radiogroup; verify against live DOM.
        By genderOption = By.xpath("//div[@role='radio'][.//span[normalize-space()='" + gender + "']]");
        waitUtils.click(genderOption);
    }

    public void addPassenger() {
        waitUtils.click(addPassengerButton);
    }

    /** True when the Continue/Pay control is present. Test stops here - payment is never submitted. */
    public boolean isPaymentStepReachable() {
        return waitUtils.isDisplayed(proceedToPaymentButton) || waitUtils.isDisplayed(payButton);
    }

    public void clickProceedToPay() {
        waitUtils.click(proceedToPaymentButton);
    }

    public String getValidationMessage() {
        return waitUtils.isDisplayed(validationError) ? waitUtils.getText(validationError) : "";
    }

    // ---------------------------------------------------------------------------------------------
    // Payment page: DEBIT CARD DETAILS ARE ENTERED, BUT THE PAY BUTTON IS NEVER CLICKED.
    // Card values come from config.properties (cardNumber/cardName/cardExpiry/cardCvv) - use a TEST card only.
    // Payment gateways usually render the card form inside an iframe, so every lookup tries the page and each iframe.
    // ---------------------------------------------------------------------------------------------

    private static String lower(String attr) {
        return "translate(" + attr + ",'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')";
    }

    /** Waits for the payment screen: a card input (page or iframe), a card option, or a payment URL. */
    public boolean isPaymentPageDisplayed() {
        long end = System.currentTimeMillis() + 25000;
        while (System.currentTimeMillis() < end) {
            String url = driver.getCurrentUrl().toLowerCase();
            if (url.contains("payment") || url.contains("/pay")) return true;
            if (findInAnyFrame(cardNumberLocators()) != null || findInAnyFrame(debitOptionLocators()) != null) return true;
            try { Thread.sleep(700); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return false;
    }

    /**
     * Opens the "IRCTC Username: Not entered, tap to edit" row on the booking sheet, types the username and confirms it.
     * Only the username is entered here - never a password or OTP. The edit UI is not known in advance, so the input is
     * found by label/placeholder first, then as the last visible text input, and the confirm button by common labels.
     */
    public void enterIrctcUsername(String username) {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        By row = By.xpath("//*[@role='button'][starts-with(normalize-space(@aria-label),'IRCTC Username') or starts-with(normalize-space(.),'IRCTC Username')]");
        long end = System.currentTimeMillis() + 15000;
        WebElement input = null;
        long lastTap = 0;
        while (System.currentTimeMillis() < end && input == null) {
            try {
                if (System.currentTimeMillis() - lastTap > 5000) {      // tap once, then give the sheet time to open
                    for (WebElement r : driver.findElements(row)) {
                        if (r.isDisplayed()) { js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", r); lastTap = System.currentTimeMillis(); break; }
                    }
                }
                for (By by : java.util.List.of(
                        By.xpath("//input[contains(" + lower("@placeholder") + ",'irctc') or contains(" + lower("@aria-label") + ",'irctc')"
                                + " or contains(" + lower("@id") + ",'irctc') or contains(" + lower("@name") + ",'irctc')"
                                + " or contains(" + lower("@placeholder") + ",'username') or contains(" + lower("@aria-label") + ",'username')]"),
                        By.xpath("(//*[@role='dialog']//input[not(@type='hidden') and not(@type='checkbox') and not(@type='radio')])[last()]"))) {
                    for (WebElement e : driver.findElements(by)) {
                        // The row itself holds a read-only, aria-hidden copy of the field (not clickable, behind the sheet overlay);
                        // only the editable input of the opened sheet is usable.
                        if (e.isDisplayed() && e.isEnabled() && e.getAttribute("readonly") == null
                                && !"true".equals(e.getAttribute("aria-hidden"))) { input = e; break; }
                    }
                    if (input != null) break;
                }
            } catch (org.openqa.selenium.WebDriverException ignored) { }
            if (input == null) { try { Thread.sleep(600); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); } }
        }
        if (input == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No IRCTC username input appeared after tapping the row. " + paymentBlockerSnapshot());
        }
        input.click();
        input.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
        input.sendKeys(username);
        try {
            String typed = input.getAttribute("value");
            if (typed == null || !typed.equals(username)) {     // React-controlled input ignored the keys: set it the way React expects
                js.executeScript("var el=arguments[0];var d=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value');"
                        + "d.set.call(el,arguments[1]);el.dispatchEvent(new Event('input',{bubbles:true}));"
                        + "el.dispatchEvent(new Event('change',{bubbles:true}));", input, username);
            }
        } catch (org.openqa.selenium.WebDriverException ignored) { }
        String t = lower("normalize-space(.)");
        String a = lower("@aria-label");
        for (String label : java.util.List.of("check username", "check my username", "save", "done", "confirm", "submit", "update", "verify", "proceed")) {
            try {
                for (WebElement b : driver.findElements(By.xpath("//button[normalize-space(.)!='' and (starts-with(" + t + ",'" + label + "') or starts-with(" + a + ",'" + label + "'))]"))) {
                    if (b.isDisplayed() && b.isEnabled()) { js.executeScript("arguments[0].click();", b); return; }
                }
            } catch (org.openqa.selenium.WebDriverException ignored) { }
        }
        try { input.sendKeys(org.openqa.selenium.Keys.ENTER); } catch (org.openqa.selenium.WebDriverException ignored) { }
    }

    /** Quick (non-waiting) check: are we on a payment screen / card form right now? */
    private boolean isPaymentPageNow() {
        try {
            String url = driver.getCurrentUrl().toLowerCase();
            if (url.contains("payment") || url.contains("/pay") || url.contains("checkout")) return true;
        } catch (org.openqa.selenium.WebDriverException ignored) { }
        boolean card = findInAnyFrame(cardNumberLocators()) != null;
        driver.switchTo().defaultContent();
        if (card) return true;
        // Payment method list (Debit card / UPI / ...) shown and the booking sheet's "Continue, Amount" button is gone.
        boolean methods = findInAnyFrame(debitOptionLocators()) != null;
        driver.switchTo().defaultContent();
        return methods && !waitUtils.isDisplayed(proceedToPaymentButton);
    }

    /** Clicks the first displayed button whose text/aria-label contains ALL the given (lower-case) fragments. */
    private boolean clickButtonWith(String... fragments) {
        StringBuilder cond = new StringBuilder();
        for (String f : fragments) {
            if (cond.length() > 0) cond.append(" and ");
            cond.append("(contains(").append(lower("@aria-label")).append(",'").append(f).append("') or contains(")
                .append(lower("normalize-space(.)")).append(",'").append(f).append("'))");
        }
        try {
            for (WebElement b : driver.findElements(By.xpath("//*[self::button or @role='button'][" + cond + "]"))) {
                if (b.isDisplayed() && b.isEnabled()) {
                    ((org.openqa.selenium.JavascriptExecutor) driver)
                            .executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", b);
                    return true;
                }
            }
        } catch (org.openqa.selenium.WebDriverException ignored) { }
        return false;
    }

    /** Clicks the smallest visible element (any tag) whose own text contains the fragment - for prompts that are not <button>s. */
    private boolean clickAnyElementWithText(String fragment) {
        try {
            for (WebElement e : driver.findElements(By.xpath("//*[not(self::script) and not(self::style) and not(self::body) and contains("
                    + lower("normalize-space(text())") + ",'" + fragment + "')]"))) {
                if (e.isDisplayed()) {
                    ((org.openqa.selenium.JavascriptExecutor) driver)
                            .executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", e);
                    return true;
                }
            }
        } catch (org.openqa.selenium.WebDriverException ignored) { }
        return false;
    }

    /**
     * Gets to the payment page whatever prompts appear on the way. Each round, in this order:
     *  1. payment page reached -> done;
     *  2. IRCTC prompt buttons "Check My Username" / "I remember my password" (formerly "I Know my Password") -> click;
     *  3. refund sheet "Continue without adding" (formerly "I don't want Full Fare refund") -> click;
     *  4. otherwise "Continue, Amount ..." -> click.
     * No password is typed here; if the site asks for one, this stops with a snapshot of what is on screen.
     */
    public boolean proceedToPaymentPage() {
        long end = System.currentTimeMillis() + 75000;
        long lastContinue = 0;
        while (System.currentTimeMillis() < end) {
            if (isPaymentPageNow()) return true;
            boolean acted = clickButtonWith("check username")
                    || clickButtonWith("check my username")
                    || clickButtonWith("i remember my password")     // current redBus wording
                    || clickButtonWith("i know my password")         // older wording
                    || clickAnyElementWithText("remember my password")
                    || clickAnyElementWithText("know my password")
                    || clickButtonWith("continue without adding")    // current refund bottom sheet (declines the paid option)
                    || clickButtonWith("don", "full fare refund")
                    || clickButtonWith("don", "full refund");
            if (acted) { System.out.println("DIAG clicked an IRCTC/refund prompt button | URL=" + driver.getCurrentUrl()); }
            if (!acted && System.currentTimeMillis() - lastContinue > 6000 && clickButtonWith("continue, amount")) {
                lastContinue = System.currentTimeMillis();
                acted = true;
            }
            try { Thread.sleep(acted ? 1200 : 700); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return isPaymentPageNow();
    }

    /** What the page shows when Continue did not lead to a payment form (login / IRCTC username / validation prompts). */
    public String paymentBlockerSnapshot() {
        String text = "";
        try {
            Object o = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var d=document.querySelector('[role=dialog]');return (d?d.innerText:document.body.innerText)||'';");
            text = o == null ? "" : o.toString().replaceAll("\\s+", " ").trim();
        } catch (Exception ignored) { }
        String pw = "";
        try {
            Object o = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var out=[];document.querySelectorAll('body *').forEach(function(e){var r=e.getBoundingClientRect();"
                    + "if(r.width<=0||r.height<=0)return;var own='';e.childNodes.forEach(function(n){if(n.nodeType===3)own+=n.textContent;});"
                    + "own=own.replace(/\\s+/g,' ').trim();var a=(e.getAttribute('aria-label')||'');"
                    + "if(/password/i.test(own+' '+a))out.push(e.tagName.toLowerCase()+(e.getAttribute('role')?'['+e.getAttribute('role')+']':'')+':'+(own||a).substring(0,70));});"
                    + "return out.slice(0,15).join(' | ');");
            pw = o == null ? "" : o.toString();
        } catch (Exception ignored) { }
        return "URL=" + driver.getCurrentUrl() + " | DIALOG_TEXT=" + (text.length() > 1500 ? text.substring(0, 1500) : text)
                + " | PASSWORD_ELEMENTS=[" + pw + "]"
                + " | Visible controls: [" + describeVisibleControls() + "]";
    }

    /**
     * Opens the card form on the payment page: clicks the innermost visible "Debit card" / "Cards" element (not a large
     * container that merely contains that text) and waits until a card-number field appears. No-op if the form is open.
     */
    public void selectDebitCardOption() {
        if (waitForCardField(2000)) return;
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        String finder = "var re=new RegExp(arguments[0],'i'),out=[];document.querySelectorAll('body *').forEach(function(e){"
                + "var r=e.getBoundingClientRect();if(r.width<=0||r.height<=0)return;"
                + "var t=((e.innerText||'')+' '+(e.getAttribute('aria-label')||'')).replace(/\\s+/g,' ').trim();"
                + "if(t.length>0&&t.length<60&&re.test(t))out.push(e);});"
                // keep only innermost matches
                + "return out.filter(function(e){return !out.some(function(o){return o!==e&&e.contains(o);});});";
        for (String pattern : new String[]{"debit", "credit\\s*/?\\s*debit|^cards?$|card"}) {
            try {
                driver.switchTo().defaultContent();
                @SuppressWarnings("unchecked")
                java.util.List<WebElement> hits = (java.util.List<WebElement>) js.executeScript(finder, pattern);
                for (WebElement hit : hits) {
                    try {
                        js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", hit);
                    } catch (org.openqa.selenium.WebDriverException ignored) { continue; }
                    if (waitForCardField(4000)) return;
                }
            } catch (org.openqa.selenium.WebDriverException ignored) { }
        }
        // Last resort: the older locator list.
        WebElement opt = findInAnyFrame(debitOptionLocators());
        if (opt != null) {
            try { js.executeScript("arguments[0].scrollIntoView({block:'center'});arguments[0].click();", opt); } catch (org.openqa.selenium.WebDriverException ignored) { }
        }
        driver.switchTo().defaultContent();
        waitForCardField(4000);
    }

    private boolean waitForCardField(long millis) {
        long end = System.currentTimeMillis() + millis;
        do {
            boolean found = findInAnyFrame(cardNumberLocators()) != null;
            driver.switchTo().defaultContent();
            if (found) return true;
            try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        } while (System.currentTimeMillis() < end);
        return false;
    }

    public void enterDebitCardDetails(String number, String holder, String expiry, String cvv) {
        boolean ok = fillCardField(cardNumberLocators(), number)
                & fillCardField(cardNameLocators(), holder)
                & fillCardField(cardExpiryLocators(), expiry)
                & fillCardField(cardCvvLocators(), cvv);
        driver.switchTo().defaultContent();
        if (!ok) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Could not fill every debit card field. Inputs/iframes found: [" + describePaymentInputs() + "] | " + paymentBlockerSnapshot());
        }
    }

    /** True when the card-number field holds the digits that were typed (spaces/masking ignored). Pay is not clicked. */
    public boolean isCardNumberFilled(String number) {
        WebElement f = findInAnyFrame(cardNumberLocators());
        try {
            if (f == null) return false;
            String v = f.getAttribute("value");
            String digits = v == null ? "" : v.replaceAll("\\D", "");
            String last4 = number.replaceAll("\\D", "");
            return !digits.isEmpty() && digits.endsWith(last4.substring(Math.max(0, last4.length() - 4)));
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    private boolean fillCardField(java.util.List<By> locators, String value) {
        for (int i = 0; i < 12; i++) {
            WebElement f = findInAnyFrame(locators);      // leaves the driver inside the frame that holds it
            if (f != null) {
                try {
                    f.click();
                    f.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
                    f.sendKeys(value);
                    driver.switchTo().defaultContent();
                    return true;
                } catch (org.openqa.selenium.WebDriverException ignored) { }
            }
            driver.switchTo().defaultContent();
            try { Thread.sleep(600); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        return false;
    }

    /** First displayed element matching any locator, searching the page and then every iframe. Driver stays in that frame. */
    private WebElement findInAnyFrame(java.util.List<By> locators) {
        try {
            driver.switchTo().defaultContent();
            WebElement hit = firstDisplayed(locators);
            if (hit != null) return hit;
            int frames = driver.findElements(By.tagName("iframe")).size();
            for (int i = 0; i < frames; i++) {
                try {
                    driver.switchTo().defaultContent();
                    driver.switchTo().frame(driver.findElements(By.tagName("iframe")).get(i));
                    hit = firstDisplayed(locators);
                    if (hit != null) return hit;
                } catch (org.openqa.selenium.WebDriverException ignored) { }
            }
        } catch (org.openqa.selenium.WebDriverException ignored) { }
        driver.switchTo().defaultContent();
        return null;
    }

    private WebElement firstDisplayed(java.util.List<By> locators) {
        for (By by : locators) {
            try {
                for (WebElement e : driver.findElements(by)) if (e.isDisplayed()) return e;
            } catch (org.openqa.selenium.WebDriverException ignored) { }
        }
        return null;
    }

    private java.util.List<By> cardNumberLocators() {
        return java.util.List.of(
                By.xpath("//input[@autocomplete='cc-number' or " + lower("@name") + "='card_number' or " + lower("@name") + "='cardnumber' or "
                        + "contains(" + lower("@placeholder") + ",'card number') or contains(" + lower("@aria-label") + ",'card number') or "
                        + "contains(" + lower("@id") + ",'card_number') or contains(" + lower("@id") + ",'cardnumber')]"),
                // Looser fallback: any card-ish input that is not the name / expiry / cvv field.
                By.xpath("//input[(contains(" + lower("@placeholder") + ",'card') or contains(" + lower("@aria-label") + ",'card') or "
                        + "contains(" + lower("@id") + ",'card') or contains(" + lower("@name") + ",'card')) and "
                        + "not(contains(" + lower("@placeholder") + ",'name') or contains(" + lower("@aria-label") + ",'name') or "
                        + "contains(" + lower("@id") + ",'name') or contains(" + lower("@name") + ",'name') or "
                        + "contains(" + lower("@placeholder") + ",'holder') or contains(" + lower("@placeholder") + ",'expir') or contains(" + lower("@placeholder") + ",'cvv'))]"));
    }

    private java.util.List<By> cardNameLocators() {
        return java.util.List.of(
                By.xpath("//input[@autocomplete='cc-name' or " + lower("@name") + "='card_name' or contains(" + lower("@name") + ",'cardholder') or "
                        + "contains(" + lower("@placeholder") + ",'name on') or contains(" + lower("@placeholder") + ",'card holder') or "
                        + "contains(" + lower("@placeholder") + ",'cardholder') or contains(" + lower("@aria-label") + ",'name on')]"));
    }

    private java.util.List<By> cardExpiryLocators() {
        return java.util.List.of(
                By.xpath("//input[@autocomplete='cc-exp' or contains(" + lower("@name") + ",'expiry') or contains(" + lower("@name") + ",'card_expiry') or "
                        + "contains(" + lower("@placeholder") + ",'mm') or contains(" + lower("@placeholder") + ",'expiry') or "
                        + "contains(" + lower("@aria-label") + ",'expiry')]"));
    }

    private java.util.List<By> cardCvvLocators() {
        return java.util.List.of(
                By.xpath("//input[@autocomplete='cc-csc' or contains(" + lower("@name") + ",'cvv') or contains(" + lower("@name") + ",'cvc') or "
                        + "contains(" + lower("@placeholder") + ",'cvv') or contains(" + lower("@placeholder") + ",'cvc') or "
                        + "contains(" + lower("@aria-label") + ",'cvv') or contains(" + lower("@aria-label") + ",'security code')]"));
    }

    private java.util.List<By> debitOptionLocators() {
        String t = lower("normalize-space(.)");
        String a = lower("@aria-label");
        return java.util.List.of(
                By.xpath("//*[self::button or @role='button' or @role='radio' or self::label or self::div or self::span]"
                        + "[contains(" + t + ",'debit card') or contains(" + a + ",'debit card')]"),
                By.xpath("//*[self::button or @role='button' or @role='radio' or self::label or self::div or self::span]"
                        + "[normalize-space(.)='Card' or normalize-space(.)='Cards' or contains(" + t + ",'credit / debit') or contains(" + t + ",'credit/debit')]"));
    }

    private String describePaymentInputs() {
        try {
            driver.switchTo().defaultContent();
            Object o = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var o=[];document.querySelectorAll('input').forEach(function(e){var r=e.getBoundingClientRect();"
                    + "if(r.width>0)o.push('input:'+(e.name||e.id||e.placeholder||e.getAttribute('aria-label')||e.type));});"
                    + "document.querySelectorAll('iframe').forEach(function(f){o.push('iframe:'+(f.title||f.name||f.src||'').substring(0,60));});"
                    + "return o.slice(0,25).join(' | ');");
            return o == null ? "" : o.toString();
        } catch (Exception e) {
            return "could not read page: " + e.getClass().getSimpleName();
        }
    }
}
