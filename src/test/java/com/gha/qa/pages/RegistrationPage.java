package com.gha.qa.pages;

import com.gha.qa.config.Settings;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * @author Juber Shaikh
 */

public class RegistrationPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Random random = new Random();

    private final Map<String, String> details = new LinkedHashMap<>();

    private final By stepOne =
            By.xpath("//*[normalize-space(.)='Step 1 of 3']");

    private final By language =
            By.cssSelector("input[placeholder='Please enter your language']");

    private final By firstName =
            By.cssSelector("input.tid-inputFirstName");

    private final By lastName =
            By.cssSelector("input.tid-inputLastName");

    private final By email =
            By.cssSelector("input[placeholder='Your email address']");

    private final By city =
            By.cssSelector("input.tid-inputCity");

    private final By country =
            By.cssSelector("input[placeholder='Select your country']");

    // Provisional locator: verify against the HTML when State appears.
    private final By state =
            By.cssSelector("input[placeholder='Select your state']");

    private final By stepTwoHeading =
            By.xpath("//h3[normalize-space()='Your Login Details']");

    private final By stepTwoIndicator =
            By.xpath("//span[normalize-space()='Step 2 of 3']");

    private final By stepTwoEmail = By.xpath(
            "//form[.//h3[normalize-space()='Your Login Details']]"
                    + "//input[contains(@class,'tid-inputUserName')]"
    );

    private final By passwordField =
            By.cssSelector("input.tid-inputPassword");

    private final By confirmPasswordField =
            By.cssSelector("input.tid-confirmPassword");

    private final By nextButton =
            By.cssSelector("button.tid-nextBtn");

    private final By stepTwoNextButton = By.xpath(
            "//form[.//span[normalize-space()='Step 2 of 3']]"
                    + "//button[contains(@class,'tid-nextBtn')]"
    );

    private final By stepThreeIndicator =
            By.xpath("//span[normalize-space()='Step 3 of 3']");

    private final By stepThreeHeading = By.xpath(
            "//form[.//span[normalize-space()='Step 3 of 3']]"
                    + "//div[normalize-space()='Be the first to know']"
    );

    private final By confirmButton =
            By.cssSelector("button.tid-confirmBtn");

    private final By passwordMismatchError = By.xpath(
            "//span[contains(@class,'text-danger')"
                    + " and normalize-space(.)="
                    + "'Passwords do not match. Please re-enter your password.']"
    );


    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                        Long.parseLong(Settings.get("wait.seconds"))
                )
        );
    }

    public boolean isStepOneVisible() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepOne)
        ).isDisplayed();
    }

    public Map<String, String> fillRandomDetails() {
        details.clear();

        details.put("language", selectRandomOption(language));
        details.put("firstName", randomString(6));
        details.put("lastName", randomString(7));

        // Four-digit suffix, matching examples such as 2009.
        int randomNumber = 1000 + random.nextInt(9000);

        String generatedEmail =
                details.get("firstName")
                        + details.get("lastName")
                        + randomNumber
                        + "@gha.com";

        details.put("email", generatedEmail);

        type(firstName, details.get("firstName"));
        type(lastName, details.get("lastName"));
        type(email, details.get("email"));

        details.put("country", selectRandomOption(country));

        boolean stateShown;

        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(
                            ExpectedConditions.visibilityOfElementLocated(state)
                    );

            stateShown = true;
        } catch (TimeoutException notShown) {
            stateShown = false;
        }

        details.put(
                "state",
                stateShown ? selectRandomOption(state) : "Not displayed"
        );

        details.put("city", "Test City");
        type(city, details.get("city"));

        return new LinkedHashMap<>(details);
    }

    private String randomString(int length) {
        String letters = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(
                    letters.charAt(random.nextInt(letters.length()))
            );
        }

        return result.toString();
    }

    public boolean fieldsContainGeneratedDetails() {
        if (details.isEmpty()) {
            return false;
        }

        boolean fieldsMatch =
                value(firstName).equals(details.get("firstName"))
                        && value(lastName).equals(details.get("lastName"))
                        && value(email).equals(details.get("email"))
                        && value(city).equals(details.get("city"))
                        && value(language).equals(details.get("language"))
                        && value(country).equals(details.get("country"));

        if (!details.get("state").equals("Not displayed")) {
            fieldsMatch = fieldsMatch
                    && value(state).equals(details.get("state"));
        } else {
            fieldsMatch = fieldsMatch
                    && driver.findElements(state)
                    .stream()
                    .noneMatch(WebElement::isDisplayed);
        }

        return fieldsMatch
                && isStepOneVisible()
                && wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        nextButton
                )
        ).isDisplayed();
    }

    private void type(By locator, String text) {
        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );

        input.clear();
        input.sendKeys(text);
    }

    private String value(By locator) {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        ).getDomProperty("value");
    }

    private String pick(String... values) {
        return values[random.nextInt(values.length)];
    }

    private String selectRandomOption(By inputLocator) {
        WebElement input = wait.until(
                ExpectedConditions.elementToBeClickable(inputLocator)
        );

        input.click();

        WebElement dropdown = input.findElement(
                By.xpath("./ancestor::*[@role='combobox'][1]")
        );

        wait.until(d ->
                "true".equals(dropdown.getDomAttribute("aria-expanded"))
        );

        List<WebElement> options = wait.until(d -> {
            List<WebElement> choices = new ArrayList<>();

            for (WebElement option : dropdown.findElements(
                    By.cssSelector("[role='option']")
            )) {
                String text =
                        option.getDomProperty("textContent").trim();

                if (option.isEnabled()
                        && !"true".equals(
                        option.getDomAttribute("aria-disabled")
                )
                        && !text.isEmpty()
                        && !text.equalsIgnoreCase("Select")) {

                    choices.add(option);
                }
            }

            return choices.isEmpty() ? null : choices;
        });

        WebElement selected =
                options.get(random.nextInt(options.size()));

        String selectedText =
                selected.getDomProperty("textContent").trim();

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'nearest'});",
                selected
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(selected)
        ).click();

        wait.until(d ->
                selectedText.equals(
                        d.findElement(inputLocator).getDomProperty("value")
                )
        );

        return selectedText;
    }

    public void clickNextOnStepOne() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepOne)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(nextButton)
        ).click();
    }

    public boolean isStepTwoVisible() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepTwoHeading)
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepTwoIndicator)
        ).isDisplayed();
    }

    public String getStepTwoEmail() {
        return value(stepTwoEmail);
    }

    public String getGeneratedEmail() {
        String generatedEmail = details.get("email");

        if (generatedEmail == null) {
            throw new IllegalStateException(
                    "Step 1 details must be generated first"
            );
        }

        return generatedEmail;
    }

    public boolean isStepTwoEmailDisabled() {
        return !wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepTwoEmail)
        ).isEnabled();
    }

    public void enterPasswordAndConfirmation(String password) {
        type(passwordField, password);
        type(confirmPasswordField, password);
    }

    public boolean passwordFieldsMatch(String expectedPassword) {
        return expectedPassword.equals(value(passwordField))
                && expectedPassword.equals(value(confirmPasswordField));
    }

    public void clickNextOnStepTwo() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepTwoIndicator)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(stepTwoNextButton)
        ).click();
    }

    public boolean isStepThreeVisible() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepThreeIndicator)
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepThreeHeading)
        ).isDisplayed();
    }

    public boolean isConfirmButtonVisible() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(confirmButton)
        ).isDisplayed();
    }

    public void enterMismatchedPasswords(String password) {
        type(passwordField, password);
        type(confirmPasswordField, password + "X");
    }

    public boolean passwordsAreDifferent() {
        return !value(passwordField).equals(value(confirmPasswordField));
    }

    public void attemptNextWithMismatchedPasswords() {
        WebElement button = wait.until(
                ExpectedConditions.visibilityOfElementLocated(stepTwoNextButton)
        );

        // A disabled Next button is also a valid way to prevent progression.
        if (button.isEnabled()) {
            button.click();
        }
    }

    public boolean isStillOnStepTwo() {
        return isStepTwoVisible()
                && driver.findElements(stepThreeIndicator)
                .stream()
                .noneMatch(WebElement::isDisplayed);
    }

    public String getPasswordMismatchError() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        passwordMismatchError
                )
        ).getText();
    }
}
