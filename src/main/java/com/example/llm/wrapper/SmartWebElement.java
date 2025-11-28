/**
 * @author: Navdeep
 * Date: 2025-10-15
 * Time: 10:36 p.m.
 */
package com.example.llm.wrapper;

import com.example.llm.prompts.AITestEnhancer;
import com.example.llm.prompts.SmartElementLocator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.IOException;

public class SmartWebElement {
    private static final String apiKey=System.getProperty("api");
    private static final String model="gpt-4o";//gpt-3.5-turbo
    AITestEnhancer aiEnhancer = new AITestEnhancer(apiKey, model);


    public WebElement smartWebElement(WebDriver driver, By by, String elementDescription) throws IOException {
        WebElement ele;
        try {
            ele=  driver.findElement(by);
        }catch(Exception e){
            System.out.println(".........Exception Occur during regular locator, Entering into AI locator.............");
            SmartElementLocator smartLocator = new SmartElementLocator(driver, aiEnhancer);
            ele=  smartLocator.findElementSmart(elementDescription);
        }
        return ele;
    }
}
