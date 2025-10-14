package com.project.intern.config;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.HashMap;
import java.util.Map;

@Getter
@ToString
@Accessors(fluent = true)
@Builder(toBuilder = true)
public class BrowserConfig {

    @Builder.Default private final BrowserType browser = BrowserType.FIREFOX;
    @Builder.Default private final boolean headless = false;
    @Builder.Default private final boolean incognito = true;
    @Builder.Default private final boolean disablePasswordManager = true;
    @Builder.Default private final int explicitWaitSeconds = 10;
    @Builder.Default private final String baseUrl = "https://www.saucedemo.com/";

    public ChromeOptions toChromeOptions() {
        ChromeOptions opts = new ChromeOptions();
        if (incognito) opts.addArguments("--incognito");
        if (headless)  opts.addArguments("--headless=new");

        if (disablePasswordManager) {
            Map<String, Object> prefs = new HashMap<>();
            prefs.put("credentials_enable_service", false);
            prefs.put("profile.password_manager_enabled", false);
            prefs.put("autofill.profile_enabled", false);
            prefs.put("autofill.credit_card_enabled", false);
            opts.setExperimentalOption("prefs", prefs);
            opts.addArguments(
                    "--disable-save-password-bubble",
                    "--disable-features=PasswordManagerOnboarding,PasswordLeakDetection,PasswordCheck"
            );
        }
        return opts;
    }

    public FirefoxOptions toFirefoxOptions() {
        FirefoxOptions opts = new FirefoxOptions();
        if (incognito) opts.addArguments("-private");
        if (headless)  opts.addArguments("-headless");

        if (disablePasswordManager) {
            opts.addPreference("signon.rememberSignons", false);
            opts.addPreference("signon.autofillForms", false);
            opts.addPreference("signon.generation.enabled", false);
            opts.addPreference("extensions.formautofill.creditCards.enabled", false);
            opts.addPreference("extensions.formautofill.addresses.enabled", false);
        }
        return opts;
    }
}
