package com.narayana.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.UUID;

public class ECommerceAndApiTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(groups = {"API"})
    public void testCreateUserAPI() {
        String body = "{\"name\":\"Alex Fletcher\",\"job\":\"QA Lead\"}";
        Response response = RestAssured.given().header("Content-Type", "application/json")
                .body(body)
                .post("https://reqres.in/api/users");

        Assert.assertEquals(response.getStatusCode(), 201);
        Assert.assertTrue(response.asString().contains("Alex Fletcher"));
        Assert.assertTrue(response.asString().contains("QA Lead"));
        Assert.assertTrue(response.asString().contains("id"));
        Assert.assertTrue(response.asString().contains("createdAt"));
    }

    @Test(groups = {"API"})
    public void testGetUserAPI() {
        Response response = RestAssured.get("https://reqres.in/api/users/2");

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("data.id"), 2);
        Assert.assertEquals(response.jsonPath().getString("data.first_name"), "Janet");
    }

    @Test(groups = {"UI"})
    public void testECommerceFlow() {
        driver.get("https://demo.nopcommerce.com/");

        driver.findElement(By.className("ico-register")).click();
        driver.findElement(By.id("gender-male")).click();
        driver.findElement(By.id("FirstName")).sendKeys("Alex");
        driver.findElement(By.id("LastName")).sendKeys("Fletcher");
        new Select(driver.findElement(By.name("DateOfBirthDay"))).selectByVisibleText("10");
        new Select(driver.findElement(By.name("DateOfBirthMonth"))).selectByVisibleText("March");
        new Select(driver.findElement(By.name("DateOfBirthYear"))).selectByVisibleText("1990");

        String email = "alex" + UUID.randomUUID() + "@test.com";
        driver.findElement(By.id("Email")).sendKeys(email);
        driver.findElement(By.id("Password")).sendKeys("Password123!");
        driver.findElement(By.id("ConfirmPassword")).sendKeys("Password123!");
        driver.findElement(By.id("register-button")).click();

        Assert.assertTrue(driver.getPageSource().contains("Your registration completed"));

        driver.findElement(By.className("ico-login")).click();
        driver.findElement(By.id("Email")).sendKeys(email);
        driver.findElement(By.id("Password")).sendKeys("Password123!");
        driver.findElement(By.cssSelector("button.login-button")).click();

        Assert.assertTrue(driver.findElement(By.className("ico-logout")).isDisplayed());

        driver.findElement(By.id("small-searchterms")).sendKeys("Apple MacBook Pro 13-inch");
        driver.findElement(By.cssSelector("button.search-box-button")).click();
        Assert.assertTrue(driver.getPageSource().contains("Apple MacBook Pro 13-inch"));

        Actions actions = new Actions(driver);
        WebElement computersMenu = driver.findElement(By.xpath("//ul[@class='top-menu notmobile']//a[normalize-space()='Computers']"));
        actions.moveToElement(computersMenu).perform();
        driver.findElement(By.xpath("//ul[@class='top-menu notmobile']//a[normalize-space()='Notebooks']")).click();

        Assert.assertEquals(driver.getTitle(), "nopCommerce demo store. Notebooks");

        driver.findElement(By.linkText("Apple MacBook Pro 13-inch")).click();
        driver.findElement(By.id("add-to-cart-button-4")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("p.content")));
        Assert.assertTrue(driver.getPageSource().contains("The product has been added to your shopping cart"));

        driver.findElement(By.cssSelector("a.ico-cart")).click();
        driver.findElement(By.id("termsofservice")).click();
        driver.findElement(By.id("checkout")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("BillingNewAddress.FirstName")));
        driver.findElement(By.name("BillingNewAddress.FirstName")).sendKeys("Alex");
        driver.findElement(By.name("BillingNewAddress.LastName")).sendKeys("Fletcher");
        driver.findElement(By.name("BillingNewAddress.Email")).sendKeys(email);
        driver.findElement(By.name("BillingNewAddress.CountryId")).sendKeys("India");
        driver.findElement(By.name("BillingNewAddress.City")).sendKeys("Bangalore");
        driver.findElement(By.name("BillingNewAddress.Address1")).sendKeys("123 Test Street");
        driver.findElement(By.name("BillingNewAddress.ZipPostalCode")).sendKeys("560001");
        driver.findElement(By.name("BillingNewAddress.PhoneNumber")).sendKeys("9999999999");
        driver.findElement(By.cssSelector("button.new-address-next-step-button")).click();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.shipping-method-next-step-button"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.payment-method-next-step-button"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.payment-info-next-step-button"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.confirm-order-next-step-button"))).click();

        Assert.assertTrue(driver.getPageSource().contains("Your order has been successfully processed!"));
    }
}
