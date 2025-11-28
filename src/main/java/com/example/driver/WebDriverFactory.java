/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 9:59 a.m.
 */
package com.example.driver;


import io.github.bonigarcia.wdm.managers.ChromeDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class WebDriverFactory {
    public static WebDriver createChrome() {
        ChromeDriverManager.getInstance().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        //options.setHeadless(true);
        return new ChromeDriver(options);
    }
}

