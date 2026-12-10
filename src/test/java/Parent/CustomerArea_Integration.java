package Parent;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;


public class CustomerArea_Integration {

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

    // IT1 - The profile page shows the data of the logged in account
    @Test(priority = 1)
    public void ProfilePageShowsLoggedInAccount() throws InterruptedException {

        Login();
        OpenProfilePage();

        Assert.assertTrue(d.getCurrentUrl().contains("/account/profile"),
                "Profile page did not open, current URL is " + d.getCurrentUrl());
        Assert.assertEquals(d.findElement(By.id("email")).getAttribute("value"),
                "customer@practicesoftwaretesting.com",
                "The profile page does not show the email of the logged in account");
        Assert.assertFalse(d.findElement(By.id("first_name")).getAttribute("value").isEmpty(),
                "The first name is empty on the profile page");
        Assert.assertFalse(d.findElement(By.id("last_name")).getAttribute("value").isEmpty(),
                "The last name is empty on the profile page");
    }

    // IT2 - Change the phone and the street, save, and verify the new values are stored
    @Test(priority = 2)
    public void UpdatePhoneAndStreet() throws InterruptedException {

        Login();
        OpenProfilePage();

        ReplaceText("phone", "06641234567");
        Thread.sleep(1000);
        ReplaceText("street", "Tahrir Street 12");
        Thread.sleep(1000);

        d.findElement(By.cssSelector("[data-test='update-profile-submit']")).click();
        Thread.sleep(3000);

        Assert.assertTrue(d.findElement(By.cssSelector(".alert-success")).isDisplayed(),
                "No success message was shown after saving the profile");

        // reload the page so the values come back from the server, not from the form
        OpenProfilePage();

        Assert.assertEquals(d.findElement(By.id("phone")).getAttribute("value"), "06641234567",
                "The new phone number was not saved");
        Assert.assertEquals(d.findElement(By.id("street")).getAttribute("value"), "Tahrir Street 12",
                "The new street was not saved");
    }

    // IT3 - Saving the profile with an empty phone number is rejected
    @Test(priority = 3)
    public void SaveWithoutPhoneIsRejected() throws InterruptedException {

        Login();
        OpenProfilePage();

        d.findElement(By.id("phone")).sendKeys(Keys.CONTROL + "a");
        d.findElement(By.id("phone")).sendKeys(Keys.BACK_SPACE);
        Thread.sleep(1000);

        d.findElement(By.cssSelector("[data-test='update-profile-submit']")).click();
        Thread.sleep(3000);

        Assert.assertEquals(d.findElements(By.cssSelector(".alert-success")).size(), 0,
                "The profile was saved even though the phone number was empty");
        Assert.assertTrue(d.getCurrentUrl().contains("/account/profile"),
                "The page changed after a rejected save, current URL is " + d.getCurrentUrl());
    }

    // ================= HELPERS =================

    // Sign in with the documented demo customer account
    public void Login() throws InterruptedException {
        d.navigate().to("https://practicesoftwaretesting.com/auth/login");
        Thread.sleep(3000);
        d.findElement(By.id("email")).sendKeys("customer7@practicesoftwaretesting.com");
        Thread.sleep(1000);
        d.findElement(By.id("password")).sendKeys("Ss12Ss12@#");
        Thread.sleep(1000);
        d.findElement(By.cssSelector("[data-test='login-submit']")).click();
        Thread.sleep(4000);
    }

    // Open the profile page of the logged in account
    public void OpenProfilePage() throws InterruptedException {
        d.navigate().to("https://practicesoftwaretesting.com/account/profile");
        Thread.sleep(3000);
    }

    // Delete the old value of a field and type a new one
    public void ReplaceText(String id, String text) {
        d.findElement(By.id(id)).sendKeys(Keys.CONTROL + "a");
        d.findElement(By.id(id)).sendKeys(Keys.BACK_SPACE);
        d.findElement(By.id(id)).sendKeys(text);
    }

    // ================= AFTER =================
    // Runs after every test: close the browser
    @AfterMethod
    public void End() {
        d.quit();
    }
}
