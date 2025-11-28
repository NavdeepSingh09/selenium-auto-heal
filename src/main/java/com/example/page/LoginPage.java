/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:01 a.m.
 */
package com.example.page;

import com.example.locator.LocatorHealer;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.IOException;

public class LoginPage {
    private WebDriver driver;
    private LocatorHealer healer;

    public LoginPage(WebDriver driver, LocatorHealer healer) {
        this.driver = driver;
        this.healer = healer;
    }

    public void open(String url) {
        driver.get(url);
    }

    public void enterUsername(String username) throws IOException {
        WebElement user = healer.find("login.username", "username field");
        user.clear();
        user.sendKeys(username);
    }

    public void enterPassword(String password) throws IOException {
        WebElement pass = healer.find("login.password", "password field");
        pass.clear();
        pass.sendKeys(password);
    }

    public void clickLogin() throws IOException {
        WebElement btn = healer.find("login.submit", "login button");
        btn.click();
    }
}
