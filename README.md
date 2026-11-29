**Author:** Juber Shaikh
# GHA DISCOVERY – UI Automation

Registration automation using **Java, Selenium, Cucumber BDD, TestNG and Maven**.

## Prerequisites

- JDK 11 or newer
- Maven
- Google Chrome
- Internet access for dependency and browser-driver downloads

## Command-Line Execution

Extract or clone the project. Open a terminal in the folder containing `pom.xml`.

Verify prerequisites:

```bash
java -version
mvn -version
```

Supply a dedicated test password through the `GHA_TEST_PASSWORD` environment variable.

Run all tests:

```bash
GHA_TEST_PASSWORD='YOUR_TEST_PASSWORD' mvn clean test
```

Run registration tests only:

```bash
GHA_TEST_PASSWORD='YOUR_TEST_PASSWORD' mvn clean test -Dcucumber.filter.tags="@registration"
```

Run negative scenarios only:

```bash
GHA_TEST_PASSWORD='YOUR_TEST_PASSWORD' mvn clean test -Dcucumber.filter.tags="@negative"
```

Run without a visible browser:

```bash
GHA_TEST_PASSWORD='YOUR_TEST_PASSWORD' mvn clean test -Dheadless=true
```

Replace `YOUR_TEST_PASSWORD` with a test password meeting the website's requirements. These commands may save it in shell history. Do not commit or share commands containing the actual password.

To enter the password privately in macOS Zsh:

```zsh
(read -s 'GHA_TEST_PASSWORD?Enter test password: '; echo; export GHA_TEST_PASSWORD; mvn clean test)
```

Application URL and timeout settings are in `src/test/resources/config.properties`. Selenium Manager handles ChromeDriver automatically.

## Coverage

**Positive scenario**
- Navigate from the homepage to registration.
- Populate Step 1 and select State when displayed.
- Verify Step 2 retains the email entered in Step 1.
- Enter matching passwords and verify progression to Step 3.
- Verify the Confirm button is visible without submitting registration.

**Negative scenario**
- Enter mismatched passwords on Step 2.
- Attempt to continue.
- Verify the password mismatch message and that registration remains on Step 2.

No account is created. Generated email addresses are synthetic; mailbox access and email delivery are not tested.

## Structure and Report

Page objects contain locators and actions. Feature files describe scenarios. Step definitions contain assertions and browser hooks.

Open `target/cucumber-report.html` after execution to review results and failure screenshots.

## Limitations

Random Country selection does not guarantee State coverage on every run. Other field-validation cases are outside the current scope.

Tests run sequentially. If CAPTCHA or rate limiting blocks execution, stop and document the restriction without bypassing it.

## AI Assistance

ChatGPT assisted with framework enhancements, code drafts and documentation.