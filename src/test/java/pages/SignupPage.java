package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitUtils;

public class SignupPage {
    protected WebDriver driver;
    protected WaitUtils waitUtils;

    private final By modalIframe = By.cssSelector("iframe.modalIframe, iframe[src*='login'], iframe[src*='otp']");
    private final By mobileNumberInput = By.xpath("//input[@type='tel' and @maxlength='10']");
    private final By otpInput = By.xpath("//input[@autocomplete='one-time-code']");
    private final By verifyButton = By.xpath("//button[contains(.,'Verify')]");
    private final By incorrectOtpMessage = By.xpath("//*[contains(normalize-space(.),'Incorrect OTP')]");
    private final By countryCode = By.xpath("//span[contains(@class,'country-code') or contains(text(),'+91')] | //div[contains(@class,'flag')]/following-sibling::span[contains(text(),'+91')]");
    private final By recaptchaContainer = By.xpath("//div[contains(@class,'recaptcha') or @id='recaptcha'] | //iframe[contains(@src,'recaptcha')]");
    private final By continueButton = By.xpath("//button[@aria-label='Continue']");
    private final By errorMessage = By.xpath("//p[normalize-space()='Please enter a valid mobile number']");
    private final By passkeyButton = By.xpath("//button[contains(text(),'Face ID') or contains(text(),'fingerprint') or contains(text(),'Passkey')] | //div[contains(@class,'passkey')]");
    private final By googleSignInButton = By.xpath("//div[contains(@id,'google-signin') or contains(@class,'google-btn')] | //button[contains(.,'Google')] | //iframe[contains(@src,'google')]");

    public SignupPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        switchToModalIfPresent();
    }

    public void switchToModalIfPresent() {
        try {
            if (driver.findElements(modalIframe).size() > 0) {
                waitUtils.waitForFrameAndSwitch(modalIframe);
            }
        } catch (Exception ignored) {}
    }

    public boolean isAuthPopupDisplayed() {
        switchToModalIfPresent();
        return waitUtils.isDisplayed(mobileNumberInput);
    }

    public String getCountryCodeText() {
        switchToModalIfPresent();
        return waitUtils.isDisplayed(countryCode) ? waitUtils.getText(countryCode) : "+91";
    }

    public void enterMobileNumber(String mobileNumber) {
        switchToModalIfPresent();
        waitUtils.sendKeys(mobileNumberInput, mobileNumber);
    }

    public String getEnteredMobileNumber() {
        switchToModalIfPresent();
        return waitUtils.getAttribute(mobileNumberInput, "value");
    }

    public boolean isRecaptchaDisplayed() {
        switchToModalIfPresent();
        return waitUtils.isDisplayed(recaptchaContainer);
    }

    public boolean isContinueButtonEnabled() {
        switchToModalIfPresent();
        return waitUtils.isEnabled(continueButton);
    }

    public void clickContinue() {
        switchToModalIfPresent();
        waitUtils.click(continueButton);
    }

    public String getValidationErrorMessage() {
        switchToModalIfPresent();
        return waitUtils.isDisplayed(errorMessage) ? waitUtils.getText(errorMessage) : "";
    }

    public boolean isOtpFieldDisplayed() {
        return waitUtils.isDisplayed(otpInput);
    }

    public void enterOtp(String otp) {
        waitUtils.sendKeys(otpInput, otp);
    }

    public void clickVerify() {
        waitUtils.click(verifyButton);
    }

    public String getIncorrectOtpMessage() {
        return waitUtils.isDisplayed(incorrectOtpMessage) ? waitUtils.getText(incorrectOtpMessage) : "";
    }

    public boolean isPasskeyOptionDisplayed() {
        switchToModalIfPresent();
        return waitUtils.isDisplayed(passkeyButton);
    }

    public boolean isGoogleSignInDisplayed() {
        switchToModalIfPresent();
        return waitUtils.isDisplayed(googleSignInButton);
    }
}
