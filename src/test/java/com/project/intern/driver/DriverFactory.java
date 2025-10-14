package com.project.intern.driver;

import com.project.intern.config.BrowserConfig;
import com.project.intern.config.BrowserType;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import static com.project.intern.config.BrowserType.CHROME;
import static com.project.intern.config.BrowserType.FIREFOX;

public class DriverFactory {

    private static WebDriver driver;

    public static WebDriver getDriver(BrowserConfig config) {
        if (driver == null) {
            switch (config.browser()) {
                case CHROME -> {
                    WebDriverManager.chromedriver().setup();
                    driver = new ChromeDriver(config.toChromeOptions());
                }
                case FIREFOX -> {
                    WebDriverManager.firefoxdriver().setup();
                    driver = new FirefoxDriver(config.toFirefoxOptions());
                }
                default -> throw new IllegalArgumentException("Browser not supported: " + config.browser());
            }
        }
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
