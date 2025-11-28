/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:02 a.m.
 */
package com.example.tests;

import com.example.page.LoginPage;
import org.testng.annotations.Test;

import java.io.IOException;

public class LoginTest extends BaseTest {

    @Test
    public void testSuccessfulLogin() throws IOException {
        LoginPage page = new LoginPage(driver, healer);
        page.open("https://www.saucedemo.com/");
        page.enterUsername("standard_user");
        page.enterPassword("secret_sauce");
        page.clickLogin();
    }
}
