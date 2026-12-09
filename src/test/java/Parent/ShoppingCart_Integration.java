package Parent;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;


public class ShoppingCart_Integration {

    WebDriver d;

    // ================= BEFORE =================
    // Runs before every test: open a new browser (NOT logged in, each test logs in when it needs to)
    @BeforeMethod
    public void Preconditions() throws InterruptedException {
        d = new ChromeDriver();
        d.manage().window().maximize();
        d.navigate().to("https://practicesoftwaretesting.com/");
        Thread.sleep(3000);
    }

    // ================= TESTS =================

    // IT1 - The product that was added shows in the cart with its price
    @Test(priority = 1)
    public void CartShowsAddedProduct() throws InterruptedException {

        Login();
        AddRegularProduct();
        GoToCart();

        Assert.assertEquals(d.findElement(By.cssSelector("[data-test='product-title']")).getText(),
                "Combination Pliers", "The cart does not show the product that was added");
        Assert.assertEquals(d.findElement(By.cssSelector("[data-test='product-quantity']")).getAttribute("value"),
                "1", "A new cart line should start with quantity 1");

        double unitPrice = Money(d.findElement(By.cssSelector("[data-test='product-price']")).getText());
        double linePrice = Money(d.findElement(By.cssSelector("[data-test='line-price']")).getText());
        double total = Money(d.findElement(By.cssSelector("[data-test='cart-total']")).getText());

        Assert.assertEquals(linePrice, unitPrice, 0.001,
                "The line price is not equal to the unit price for quantity 1");
        Assert.assertEquals(total, linePrice, 0.001,
                "The cart total is not equal to the line price for one product");
    }

    // IT2 - Changing the quantity updates the line price and the cart total
    @Test(priority = 2)
    public void QuantityChangeUpdatesTotals() throws InterruptedException {

        Login();
        AddRegularProduct();
        GoToCart();

        double unitPrice = Money(d.findElement(By.cssSelector("[data-test='product-price']")).getText());

        SetQuantity("2");

        Assert.assertEquals(d.findElement(By.cssSelector("[data-test='product-quantity']")).getAttribute("value"),
                "2", "The quantity in the cart did not change to 2");

        double linePrice = Money(d.findElement(By.cssSelector("[data-test='line-price']")).getText());
        double total = Money(d.findElement(By.cssSelector("[data-test='cart-total']")).getText());

        Assert.assertEquals(linePrice, unitPrice * 2, 0.001,
                "The line price was not recalculated for quantity 2");
        Assert.assertEquals(total, linePrice, 0.001,
                "The cart total was not recalculated for quantity 2");
    }

    // IT3 - The new quantity is still there after reloading the cart page
    @Test(priority = 3)
    public void QuantitySurvivesReload() throws InterruptedException {

        Login();
        AddRegularProduct();
        GoToCart();

        double unitPrice = Money(d.findElement(By.cssSelector("[data-test='product-price']")).getText());

        SetQuantity("3");
        d.navigate().refresh();
        Thread.sleep(4000);

        Assert.assertEquals(d.findElement(By.cssSelector("[data-test='product-quantity']")).getAttribute("value"),
                "3", "The quantity was lost after reloading the cart page");

        double linePrice = Money(d.findElement(By.cssSelector("[data-test='line-price']")).getText());
        double total = Money(d.findElement(By.cssSelector("[data-test='cart-total']")).getText());

        Assert.assertEquals(linePrice, unitPrice * 3, 0.001,
                "The line price is wrong after reloading the cart page");
        Assert.assertEquals(total, linePrice, 0.001,
                "The cart total is wrong after reloading the cart page");
    }

    // ================= HELPERS =================

    // Sign in with the documented demo customer account
    public void Login() throws InterruptedException {
        d.navigate().to("https://practicesoftwaretesting.com/auth/login");
        Thread.sleep(3000);
        d.findElement(By.id("email")).sendKeys("customer@practicesoftwaretesting.com");
        Thread.sleep(1000);
        d.findElement(By.id("password")).sendKeys("welcome01");
        Thread.sleep(1000);
        d.findElement(By.cssSelector("[data-test='login-submit']")).click();
        Thread.sleep(4000);
    }

    // Add "Combination Pliers" to the cart
    public void AddRegularProduct() throws InterruptedException {
        d.navigate().to("https://practicesoftwaretesting.com/");
        Thread.sleep(3000);
        d.findElement(By.xpath("//img[@alt='Combination Pliers']")).click();
        Thread.sleep(3000);
        d.findElement(By.cssSelector("[data-test='add-to-cart']")).click();
        Thread.sleep(3000);
    }

    // Open the cart page (the cart table is on /checkout)
    public void GoToCart() throws InterruptedException {
        d.navigate().to("https://practicesoftwaretesting.com/checkout");
        Thread.sleep(3000);
    }

    // Change the quantity in the cart page
    public void SetQuantity(String value) throws InterruptedException {
        d.findElement(By.cssSelector("[data-test='product-quantity']")).sendKeys(Keys.CONTROL + "a");
        d.findElement(By.cssSelector("[data-test='product-quantity']")).sendKeys(Keys.BACK_SPACE);
        d.findElement(By.cssSelector("[data-test='product-quantity']")).sendKeys(value);
        d.findElement(By.cssSelector("[data-test='product-quantity']")).sendKeys(Keys.TAB);
        Thread.sleep(3000);
    }

    // "$14.15"  ->  14.15
    public double Money(String text) {
        return Double.parseDouble(text.replace("$", "").replace("-", "").replace(",", "").trim());
    }

    // ================= AFTER =================
    // Runs after every test: close the browser
    @AfterMethod
    public void End() {
        d.quit();
    }
}
