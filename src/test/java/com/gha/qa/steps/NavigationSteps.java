package com.gha.qa.steps;

import com.gha.qa.config.Settings;
import com.gha.qa.pages.HomePage;
import com.gha.qa.pages.RegistrationPage;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
/**
 * @author Juber Shaikh
 */
public class NavigationSteps {
    // Cucumber creates a fresh instance for each scenario. No shared static driver.
    private WebDriver driver;
    private HomePage homePage;
    private RegistrationPage registrationPage;
    private Scenario scenario;

    @Before
    public void startBrowser(Scenario scenario) {
        this.scenario = scenario;

        ChromeOptions options = new ChromeOptions();

        if (Boolean.parseBoolean(Settings.get("headless"))) {
            options.addArguments("--headless=new");
        }

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));

        homePage = new HomePage(driver);
        registrationPage = new RegistrationPage(driver);
    }

    @Given("I launch the GHA DISCOVERY application")
    public void launchApplication() { homePage.open(); }

    @Then("the home page should be visible with SignIn button")
    public void verifyHomePage() {
        Assert.assertTrue(homePage.isSignButtonVisible(), "Home page Sign In button should be visible\"");
    }

    @When("I click the home page Sign Up button")
    public void openSignUpScreen() {
        homePage.openSignUp();
    }

    @Then("registration Step 1 should be displayed")
    public void verifyRegistrationScreen() {
        Assert.assertTrue(
                registrationPage.isStepOneVisible(),
                "Registration Step 1 should be visible"
        );
    }

    @When("I fill Step 1 with random member details")
    public void fillRegistrationDetails() {
        scenario.log(
                "Generated test details: "
                        + registrationPage.fillRandomDetails()
        );
    }

    @Then("the Step 1 fields should contain the generated details")
    public void verifyRegistrationDetails() {
        Assert.assertTrue(
                registrationPage.fieldsContainGeneratedDetails(),
                "Step 1 fields should retain the generated details"
        );
    }

    @When("I click Next on registration Step 1")
    public void clickNextOnRegistrationStepOne() {
        registrationPage.clickNextOnStepOne();
    }

    @Then("registration Step 2 should be displayed")
    public void verifyRegistrationStepTwo() {
        Assert.assertTrue(
                registrationPage.isStepTwoVisible(),
                "Registration Step 2 should be displayed"
        );
    }

    @Then("the registration email should match Step 1")
    public void verifyCarriedOverEmail() {
        Assert.assertEquals(
                registrationPage.getStepTwoEmail(),
                registrationPage.getGeneratedEmail(),
                "Step 2 email should match the email entered in Step 1"
        );

        Assert.assertTrue(
                registrationPage.isStepTwoEmailDisabled(),
                "Step 2 email should be disabled"
        );
    }

    @When("I enter a password and confirm it")
    public void enterRegistrationPassword() {
        registrationPage.enterPasswordAndConfirmation(
                getRegistrationPassword()
        );
    }

    @Then("both password fields should contain the entered password")
    public void verifyPasswordFields() {
        // Boolean assertion prevents password values appearing in failure messages.
        Assert.assertTrue(
                registrationPage.passwordFieldsMatch(
                        getRegistrationPassword()
                ),
                "Both password fields should contain the supplied password"
        );
    }
    @When("I click Next on registration Step 2")
    public void clickNextOnRegistrationStepTwo() {
        registrationPage.clickNextOnStepTwo();
    }

    @Then("registration Step 3 should be displayed")
    public void verifyRegistrationStepThree() {
        Assert.assertTrue(
                registrationPage.isStepThreeVisible(),
                "Step 3 and its 'Be the first to know' heading should be visible"
        );
    }

    @Then("the registration Confirm button should be visible")
    public void verifyRegistrationConfirmButton() {
        Assert.assertTrue(
                registrationPage.isConfirmButtonVisible(),
                "The final registration Confirm button should be visible"
        );
    }

    @When("I enter mismatched registration passwords")
    public void enterMismatchedRegistrationPasswords() {
        registrationPage.enterMismatchedPasswords(
                getRegistrationPassword()
        );

        Assert.assertTrue(
                registrationPage.passwordsAreDifferent(),
                "Password and confirmation should differ for this negative test"
        );
    }

    @When("I attempt to continue with mismatched passwords")
    public void attemptToContinueWithMismatchedPasswords() {
        registrationPage.attemptNextWithMismatchedPasswords();
    }

    @Then("a password mismatch error should be displayed")
    public void verifyPasswordMismatchError() {
        Assert.assertEquals(
                registrationPage.getPasswordMismatchError(),
                "Passwords do not match. Please re-enter your password.",
                "The password mismatch validation message should be displayed"
        );
    }

    @Then("registration should remain on Step 2")
    public void verifyRegistrationRemainsOnStepTwo() {
        Assert.assertTrue(
                registrationPage.isStillOnStepTwo(),
                "Mismatched passwords should prevent progression to Step 3"
        );
    }

    private String getRegistrationPassword() {
        String password = System.getenv("GHA_TEST_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Set the GHA_TEST_PASSWORD environment variable before running"
            );
        }

        return password;
    }

    @After
    public void closeBrowser(Scenario scenario) {
        if (driver == null) return;
        try {
            if (scenario.isFailed()) {
                try {
                    scenario.attach(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES),
                            "image/png", "Failure screenshot");
                } catch (RuntimeException e) { scenario.log("Screenshot unavailable: " + e.getMessage()); }
            }
        } finally { driver.quit(); }
    }
}
