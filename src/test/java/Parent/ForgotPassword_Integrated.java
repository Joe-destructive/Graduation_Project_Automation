package Parent;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;


public class ForgotPassword_Integrated {

    WebDriver d;

    // ================= BEFORE =================
    // Runs before every test: open a new browser on the login page
    @BeforeMethod
    public void Preconditions() throws InterruptedException {
        d = new ChromeDriver();
        d.manage().window().maximize();
        d.navigate().to("https://practicesoftwaretesting.com/auth/login");
        Thread.sleep(5000);
    }

    // ================= TESTS =================

    // IT1 - The forgot password page opens from the login page
    @Test(priority = 1)
    public void ForgotPageOpensFromLogin() throws InterruptedException {

        d.findElement(By.cssSelector("[data-test='forgot-password-link']")).click();
        Thread.sleep(3000);

        Assert.assertTrue(d.getCurrentUrl().contains("forgot-password"),
                "The forgot password page did not open, current URL is " + d.getCurrentUrl());
        Assert.assertEquals(d.findElement(By.cssSelector("[data-test='email']")).getAttribute("value"),
                "", "The email field should be empty when the page opens");
    }

    // IT2 - A reset request for an existing account is accepted
    @Test(priority = 2)
    public void RequestResetForExistingAccount() throws InterruptedException {

        OpenForgotPage();

        d.findElement(By.cssSelector("[data-test='email']")).sendKeys("customer@practicesoftwaretesting.com");
        Thread.sleep(1000);
        d.findElement(By.cssSelector("[data-test='forgot-password-submit']")).click();
        Thread.sleep(4000);

        Assert.assertEquals(d.findElements(By.cssSelector("[data-test='email-error']")).size(), 0,
                "A valid existing account was rejected with an email error");
        Assert.assertTrue(d.getCurrentUrl().contains("forgot-password"),
                "The page changed after a valid reset request, current URL is " + d.getCurrentUrl());
    }

    // IT3 - An empty email is rejected
    @Test(priority = 3)
    public void EmptyEmailShowsError() throws InterruptedException {

        OpenForgotPage();

        d.findElement(By.cssSelector("[data-test='forgot-password-submit']")).click();
        Thread.sleep(3000);

        Assert.assertEquals(d.findElements(By.cssSelector("[data-test='email-error']")).size(), 1,
                "No error was shown for an empty email address");
        Assert.assertTrue(d.findElement(By.cssSelector("[data-test='email-error']")).isDisplayed(),
                "The error message for an empty email address is not visible");
    }

    // IT4 - An email without @ is rejected
    @Test(priority = 4)
    public void EmailWithoutAtShowsError() throws InterruptedException {

        OpenForgotPage();

        d.findElement(By.cssSelector("[data-test='email']")).sendKeys("marcgmail.com");
        Thread.sleep(1000);
        d.findElement(By.cssSelector("[data-test='forgot-password-submit']")).click();
        Thread.sleep(3000);

        Assert.assertEquals(d.findElements(By.cssSelector("[data-test='email-error']")).size(), 1,
                "No error was shown for an email address without @");
    }

    // IT5 - An email in capital letters is accepted
    @Test(priority = 5)
    public void UppercaseEmailIsAccepted() throws InterruptedException {

        OpenForgotPage();

        d.findElement(By.cssSelector("[data-test='email']")).sendKeys("CUSTOMER@PRACTICESOFTESTING.COM");
        Thread.sleep(1000);
        d.findElement(By.cssSelector("[data-test='forgot-password-submit']")).click();
        Thread.sleep(4000);

        Assert.assertEquals(d.findElements(By.cssSelector("[data-test='email-error']")).size(), 0,
                "An email address in capital letters was rejected");
    }

    // IT6 - The way back to the login page works
    @Test(priority = 6)
    public void BackToLoginFromForgotPage() throws InterruptedException {

        OpenForgotPage();

        d.findElement(By.cssSelector("[data-test='nav-sign-in']")).click();
        Thread.sleep(3000);

        Assert.assertTrue(d.getCurrentUrl().contains("/auth/login"),
                "The login page did not open, current URL is " + d.getCurrentUrl());
        Assert.assertTrue(d.findElement(By.id("email")).isDisplayed(),
                "The email field of the login page is not visible");
    }

    // ================= HELPERS =================

    // Open the forgot password page directly
    public void OpenForgotPage() throws InterruptedException {
        d.navigate().to("https://practicesoftwaretesting.com/auth/forgot-password");
        Thread.sleep(3000);
    }

    // ================= AFTER =================
    // Runs after every test: close the browser
    @AfterMethod
    public void End() {
        d.quit();
    }
}
