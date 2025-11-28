/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:01 a.m.
 */
package com.example.util;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WaitUtils {
        public static WebElement waitForVisible(WebDriver driver, By by, int seconds) {
        return new WebDriverWait(driver, seconds).until(ExpectedConditions.visibilityOfElementLocated(by));

    }
}
