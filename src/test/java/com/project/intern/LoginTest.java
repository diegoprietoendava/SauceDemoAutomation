package com.project.intern;

import com.project.intern.config.BrowserConfig;
import com.project.intern.config.BrowserType;
import com.project.intern.driver.DriverFactory;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

import com.project.intern.data.TestDataFacade;
import com.project.intern.data.dto.OrderFlowData;

public class LoginTest {

    WebDriver driver;
    BrowserConfig cfg;
    TestDataFacade dataFacade = new TestDataFacade();
    OrderFlowData data;

    @BeforeEach
    public void setUp() {
        // 1) Load data from the flow
        data = dataFacade.getOrderFlow();

        // 2) Config browser
        cfg = BrowserConfig.builder()
                .browser(BrowserType.FIREFOX)   // Change here for Chrome -> CHROME
                .headless(false)
                .incognito(true)
                .explicitWaitSeconds(10)
                .baseUrl(data.baseUrl)
                .build();

        // 3) Starts driver with DriverFactory
        driver = DriverFactory.getDriver(cfg);
    }

    private void logIn(String user, String password){
        driver.get(cfg.baseUrl());
        driver.findElement(By.id("user-name")).sendKeys(user);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();
    }

    @Test
    void completeFlow(){
        // Credentials loaded from data
        logIn(data.user.username, data.user.password);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(cfg.explicitWaitSeconds()));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.app_logo")));

        // Empty cart
        boolean empty = wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//span[@class='shopping_cart_badge']")));
        assertTrue(empty);

        // Add items from dataset
        for (String item : data.items) {
            driver.findElement(By.id("add-to-cart-" + item)).click();
        }

        // badge validation
        By badgeLocator = By.xpath("//*[@data-test='shopping-cart-badge']");
        WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(badgeLocator));
        assertEquals(String.valueOf(data.items.size()), badge.getText().trim());

        driver.findElement(By.cssSelector("a.shopping_cart_link")).click();
        var expectedTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@class='title']")));
        assertEquals("Your Cart", expectedTitle.getText().trim());

        // validation
        for (String item : data.items) {
            By itemLocator = By.xpath("//div[@class='cart_item']//div[@data-test='inventory-item-name' and contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + " translate('" + item.replace('-', ' ') + "','ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'))]");
            wait.until(ExpectedConditions.visibilityOfElementLocated(itemLocator));
        }

        driver.findElement(By.cssSelector("button[data-test='checkout']")).click();
        expectedTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@class='title']")));
        assertEquals("Checkout: Your Information", expectedTitle.getText().trim());

        driver.findElement(By.id("first-name")).sendKeys(data.checkout.firstName);
        driver.findElement(By.id("last-name")).sendKeys(data.checkout.lastName);
        driver.findElement(By.id("postal-code")).sendKeys(data.checkout.postalCode);
        driver.findElement(By.cssSelector("input[data-test='continue']")).click();

        expectedTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@class='title']")));
        assertEquals("Checkout: Overview", expectedTitle.getText().trim());

        driver.findElement(By.id("finish")).click();
        var expectedMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[@class='complete-header']")));
        assertEquals("Thank you for your order!", expectedMessage.getText().trim());
    }

    @AfterEach
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
