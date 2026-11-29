package com.gha.qa.pages;

import com.gha.qa.config.Settings;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
/**
 * @author Juber Shaikh
 */
public class HomePage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By homePageSignIn = By.xpath("//span[normalize-space()='SIGN IN']");
    private final By homePageSignUp = By.cssSelector("button.tid-signUpNonMember");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(Settings.get("wait.seconds"))));
    }
    public void open() { driver.get(Settings.get("base.url")); }

    public boolean isSignButtonVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(homePageSignIn)).isDisplayed();
    }


    public void openSignUp() {
        wait.until(
                ExpectedConditions.elementToBeClickable(homePageSignUp)
        ).click();
    }
}
