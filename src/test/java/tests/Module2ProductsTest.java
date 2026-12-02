package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Module 2: Products / Inventory Module
 * Site: https://www.saucedemo.com
 */
public class Module2ProductsTest {

    private static final String BASE_URL = "https://www.saucedemo.com";
    private static final String USERNAME = "standard_user";
    private static final String PASSWORD = "secret_sauce";

    private WebDriver driver;

    // ------------------------------------------------------------ Setup
    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        // Login first
        driver.get(BASE_URL);
        driver.findElement(By.id("user-name")).sendKeys(USERNAME);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.id("login-button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ---------------------------------------------------------- Helpers
    private List<String> getNames() {
        List<String> names = new ArrayList<>();
        for (WebElement e : driver.findElements(By.className("inventory_item_name"))) {
            names.add(e.getText());
        }
        return names;
    }

    private List<Double> getPrices() {
        List<Double> prices = new ArrayList<>();
        for (WebElement e : driver.findElements(By.className("inventory_item_price"))) {
            prices.add(Double.parseDouble(e.getText().replace("$", "")));
        }
        return prices;
    }

    private void sortBy(String value) {
        new Select(driver.findElement(By.className("product_sort_container")))
                .selectByValue(value);
    }

    // ------------------------------------- 2.1 عرض المنتجات (View Products)
    @Test(priority = 1)
    public void verifyProductsPageTitle() {
        String title = driver.findElement(By.className("title")).getText();
        Assert.assertEquals(title, "Products");
    }

    @Test(priority = 2)
    public void verifySixProductsDisplayed() {
        List<WebElement> items = driver.findElements(By.className("inventory_item"));
        Assert.assertEquals(items.size(), 6);
    }

    @Test(priority = 3)
    public void verifyEachProductHasImageAndButton() {
        for (WebElement item : driver.findElements(By.className("inventory_item"))) {
            Assert.assertTrue(item.findElement(By.tagName("img")).isDisplayed());
            Assert.assertTrue(item.findElement(By.tagName("button")).isDisplayed());
        }
    }

    // ------------------------------------------------ 2.2 Product Details
    @Test(priority = 4)
    public void verifyOpenProductDetails() {
        driver.findElement(By.id("item_4_title_link")).click(); // Sauce Labs Backpack
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory-item.html?id=4"));
    }

    @Test(priority = 5)
    public void verifyProductDetailsContent() {
        driver.findElement(By.id("item_4_title_link")).click();
        String name = driver.findElement(By.className("inventory_details_name")).getText();
        String desc = driver.findElement(By.className("inventory_details_desc")).getText();
        String price = driver.findElement(By.className("inventory_details_price")).getText();

        Assert.assertEquals(name, "Sauce Labs Backpack");
        Assert.assertFalse(desc.isEmpty());
        Assert.assertEquals(price, "$29.99");
    }

    @Test(priority = 6)
    public void verifyBackToProducts() {
        driver.findElement(By.id("item_4_title_link")).click();
        driver.findElement(By.id("back-to-products")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    // ------------------------------------------- 2.3 Product Name & Price
    @Test(priority = 7)
    public void verifyNamesNotEmpty() {
        for (String name : getNames()) {
            Assert.assertFalse(name.trim().isEmpty());
        }
    }

    @Test(priority = 8)
    public void verifyPriceFormat() {
        for (WebElement el : driver.findElements(By.className("inventory_item_price"))) {
            Assert.assertTrue(el.getText().startsWith("$"));
            Double.parseDouble(el.getText().replace("$", "")); // must be numeric
        }
    }

    @Test(priority = 9)
    public void verifyNameAndPriceMatchExpected() {
        Map<String, Double> expected = new LinkedHashMap<>();
        expected.put("Sauce Labs Backpack", 29.99);
        expected.put("Sauce Labs Bike Light", 9.99);
        expected.put("Sauce Labs Bolt T-Shirt", 15.99);
        expected.put("Sauce Labs Fleece Jacket", 49.99);
        expected.put("Sauce Labs Onesie", 7.99);
        expected.put("Test.allTheThings() T-Shirt (Red)", 15.99);

        List<String> names = getNames();
        List<Double> prices = getPrices();
        Map<String, Double> actual = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) {
            actual.put(names.get(i), prices.get(i));
        }
        Assert.assertEquals(actual, expected);
    }

    // --------------------------------------------- 2.4 Sorting Products
    @Test(priority = 10)
    public void verifyDefaultSortIsAZ() {
        List<String> names = getNames();
        List<String> sorted = new ArrayList<>(names);
        Collections.sort(sorted);
        Assert.assertEquals(names, sorted);
    }

    @Test(priority = 11)
    public void verifySortNameAToZ() {
        sortBy("az");
        List<String> names = getNames();
        List<String> sorted = new ArrayList<>(names);
        Collections.sort(sorted);
        Assert.assertEquals(names, sorted);
    }

    @Test(priority = 12)
    public void verifySortNameZToA() {
        sortBy("za");
        List<String> names = getNames();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(Collections.reverseOrder());
        Assert.assertEquals(names, sorted);
    }

    @Test(priority = 13)
    public void verifySortPriceLowToHigh() {
        sortBy("lohi");
        List<Double> prices = getPrices();
        List<Double> sorted = new ArrayList<>(prices);
        Collections.sort(sorted);
        Assert.assertEquals(prices, sorted);
    }

    @Test(priority = 14)
    public void verifySortPriceHighToLow() {
        sortBy("hilo");
        List<Double> prices = getPrices();
        List<Double> sorted = new ArrayList<>(prices);
        sorted.sort(Collections.reverseOrder());
        Assert.assertEquals(prices, sorted);
    }
}