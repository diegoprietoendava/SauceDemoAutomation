package com.project.intern;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

//Firefox imports.

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class LoginTest {
    WebDriver driver;

    @BeforeEach
    public void setUp() {
        // This commented code block configures Chrome
        /*
        // Download and configure the right ChromeDriver for the installed Chrome version.
        // It sets the system property (webdriver.chrome.driver) so Selenium can launch Chrome.
        WebDriverManager.chromedriver().setup();
        // Define startup options/capabilities for the Chrome browser (flags, prefs, etc.).
        ChromeOptions opts = new ChromeOptions();
        // Run Chrome without a visible UI (useful in CI or servers).
        opts.addArguments(
                "--incognito",
                "--disable-save-password-bubble",
                "--disable-features=PasswordManagerOnboarding,PasswordLeakDetection,PasswordCheck",
                "--headless=new"
        );
        // Finally, start a new Chrome browser session using the options above
        driver = new ChromeDriver(opts);*/
        //------------------------------------------------------------------------------------------------
        // The next implementation works using Firefox instead.
        WebDriverManager.firefoxdriver().setup();

        // Options for Firefox
        FirefoxOptions opts = new FirefoxOptions();
        // Incognito navigation
        opts.addArguments("-private");
        // Other settings
        opts.addPreference("signon.rememberSignons", false);
        opts.addPreference("signon.autofillForms", false);
        opts.addPreference("signon.generation.enabled", false);
        opts.addPreference("extensions.formautofill.creditCards.enabled", false);
        opts.addPreference("extensions.formautofill.addresses.enabled", false);
        // Headless if needed
        // opts.addArguments("-headless");

        driver = new FirefoxDriver(opts);
    }

    @AfterEach
    //close driver
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    public void logIn(String user, String password){
        //Function implemented for auto auth, using given credentials
        driver.get("https://www.saucedemo.com/");
        WebElement userField = driver.findElement(By.id("user-name"));
        userField.sendKeys(user);

        WebElement userPassword = driver.findElement(By.id("password"));
        userPassword.sendKeys(password);

        WebElement loginButton = driver.findElement(By.id("login-button"));
        loginButton.click();
    }

    @Test
    void completeFlow(){
        //--------------------------------------------------
        // THIS IS THE COMPLETE FLOW ASKED IN THE ASSIGNMENT
        //--------------------------------------------------
        //Login should be done before test this
        logIn("standard_user", "secret_sauce");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.app_logo")));
        // Checks if the cart is empty
        boolean empty = wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        By.xpath("//span[@class='shopping_cart_badge']") // o [data-test='shopping-cart-badge']
                )
        );
        assertTrue(empty, "The cart is not empty.");

        //Adds to cart from home screen. Element: Sauce Labs Onesie
        WebElement addToCartButton = driver.findElement(By.id("add-to-cart-sauce-labs-onesie"));
        addToCartButton.click();
        // Checks there is a 1 icon in the cart button. Also checks that the button changes ro 'remove'
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("remove-sauce-labs-onesie")));

        // Checks the "1" actually appears by the icon.
        By badgeLocator = By.xpath("//*[@data-test='shopping-cart-badge']");
        WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(badgeLocator));
        assertEquals("1", badge.getText().trim(), "The cart badge should be 1 after adding one item");

        // Now adds a second element (Sauce Labs Bike Light).
        addToCartButton = driver.findElement(By.id("add-to-cart-sauce-labs-bike-light"));
        addToCartButton.click();
        // Checks if there's two items in the cart. Should appear a "2" icon with the cart.
        badgeLocator = By.xpath("//*[@data-test='shopping-cart-badge']");
        badge = wait.until(ExpectedConditions.visibilityOfElementLocated(badgeLocator));
        assertEquals("2", badge.getText().trim(), "The cart badge should be 1 after adding one item");

        // Select the cart.
        WebElement cartIcon = driver.findElement(By.xpath("//a[@class='shopping_cart_link']"));
        cartIcon.click();

        // Check if the page loaded correctly
        var expectedTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[@class='title']")));
        assertEquals("Your Cart", expectedTitle.getText().trim(),"The webpage didn't load correctly.");

        // Locate both items
        By onesie = By.xpath(
                "//div[@class='cart_item']//div[@data-test='inventory-item-name' and normalize-space()='Sauce Labs Onesie']");
        By bike   = By.xpath(
                "//div[@class='cart_item']//div[@data-test='inventory-item-name' and normalize-space()='Sauce Labs Bike Light']");
        // Check both items.
        wait.until(ExpectedConditions.visibilityOfElementLocated(onesie));
        wait.until(ExpectedConditions.visibilityOfElementLocated(bike));

        // Click checkout button.
        WebElement checkoutButton = driver.findElement(By.xpath("//button[@data-test='checkout']"));
        checkoutButton.click();

        // Check if the page loaded
        expectedTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[@class='title']")));
        assertEquals("Checkout: Your Information",
                expectedTitle.getText().trim(),
                "The webpage didn't load correctly.");

        // Fill information.
        WebElement userName = driver.findElement(By.id("first-name"));
        userName.sendKeys("Juan");
        WebElement userLastName = driver.findElement(By.id("last-name"));
        userLastName.sendKeys("Perez");
        WebElement zipCode = driver.findElement(By.id("postal-code"));
        zipCode.sendKeys("110111");

        // Click continue button
        WebElement continueButton = driver.findElement(By.xpath("//input[@data-test='continue']"));
        continueButton.click();

        // Validate the checkout step two loaded.
        expectedTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[@class='title']")));
        assertEquals("Checkout: Overview",
                expectedTitle.getText().trim(),
                "The webpage didn't load correctly.");

        // Check if both items are added correctly
        // Those lines were reused because the location of the items are the same used in the previous checkout page
        wait.until(ExpectedConditions.visibilityOfElementLocated(onesie));
        wait.until(ExpectedConditions.visibilityOfElementLocated(bike));

        // Click the finish button
        WebElement finishButton = driver.findElement(By.id("finish"));
        finishButton.click();

        // Validate the Thank you for your order message.
        var expectedMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h2[@class='complete-header']")));
        assertEquals("Thank you for your order!",
                expectedMessage.getText().trim(),
                "The webpage didn't load correctly.");
        System.out.println("The flow was executed correctly. All OK.");
    }
}
