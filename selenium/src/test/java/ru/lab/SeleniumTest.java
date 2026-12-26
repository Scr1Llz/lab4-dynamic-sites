package ru.lab;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.Assert.*;

public class SeleniumTest {

    private static final String URL = "https://old.vyatsu.ru";

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @After
    public void quit() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void titleTest() throws Exception {
        try {
            driver.get(URL);
            assertEquals("Официальный сайт ВятГУ", driver.getTitle());
            saveScreenshot("title_success");
        } catch (Throwable e) {
            saveScreenshot("title_failure");
            throw e;
        }
    }

    @Test
    public void educationalStandardsTest() throws Exception {
        try {
            driver.get(URL);

            WebElement menu = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("#jsddm > li:first-child")
                    )
            );

            new Actions(driver).moveToElement(menu).perform();

            WebElement link = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("#jsddm a[href='/sveden/eduStandarts']")
                    )
            );

            link.click();

            wait.until(ExpectedConditions.urlContains("eduStandarts"));

            assertTrue(driver.getCurrentUrl().contains("eduStandarts"));

            saveScreenshot("education_standards_success");
        } catch (Throwable e) {
            saveScreenshot("education_standards_failure");
            throw e;
        }
    }

    @Test
    public void searchTest() throws Exception {
        try {
            driver.get(URL);

            WebElement searchField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.name("query")
                    )
            );

            searchField.sendKeys("отпуск");
            searchField.submit();

            wait.until(ExpectedConditions.urlContains("/search/"));

            List<WebElement> results = wait.until(
                    ExpectedConditions.numberOfElementsToBeMoreThan(
                            By.cssSelector("h4 a"), 0
                    )
            );

            assertFalse(results.isEmpty());

            saveScreenshot("search_success");
        } catch (Throwable e) {
            saveScreenshot("search_failure");
            throw e;
        }
    }

    @Test
    public void invalidEmailSubscriptionTest() throws Exception {
        runSubscriptionTest(
                "Некорректный email",
                "invalid-email",
                "Неправильно введен e-mail",
                "subscription_invalid"
        );
    }

    @Test
    public void occupiedEmailSubscriptionTest() throws Exception {
        runSubscriptionTest(
                "Занятый email",
                "test@example.com",
                "Указанный e-mail уже находится в базе данных",
                "subscription_occupied"
        );
    }

    @Test
    public void newEmailSubscriptionTest() throws Exception {
        runSubscriptionTest(
                "Новый email",
                "NEW",
                "Ваш адрес e-mail \"{email}\" успешно добавлен в список рассылки новостей",
                "subscription_new"
        );
    }

    private void runSubscriptionTest(
            String testName,
            String testEmail,
            String expectedMessage,
            String screenshotName
    ) throws Exception {

        try {
            driver.get(URL);

            WebElement student = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//a[contains(normalize-space(.), 'Студенту')]")
                    )
            );

            student.click();

            wait.until(ExpectedConditions.urlContains("studentu-1"));

            WebElement subscription = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.className("subscription")
                    )
            );

            WebElement email = subscription.findElement(By.name("email"));

            if (testEmail.equals("NEW")) {
                testEmail = "vyatsu"
                        + ThreadLocalRandom.current().nextInt(100000, 1000000)
                        + System.currentTimeMillis()
                        + "@example.com";
            }

            email.clear();
            email.sendKeys(testEmail);

            WebElement button = subscription.findElement(
                    By.className("submit")
            );

            button.click();

            Alert alert = wait.until(
                    ExpectedConditions.alertIsPresent()
            );

            String result = alert.getText().trim();

            alert.accept();

            System.out.println("Сценарий: " + testName);
            System.out.println("Email: " + testEmail);
            System.out.println("Результат: " + result);

            String expected = expectedMessage.replace("{email}", testEmail);

            assertEquals(
                    "Неверный ответ сервера для сценария: " + testName,
                    expected,
                    result
            );

            saveScreenshot(screenshotName + "_success");

        } catch (Throwable e) {
            try {
                driver.switchTo().alert().accept();
            } catch (NoAlertPresentException ignored) {
            }

            saveScreenshot(screenshotName + "_failure");
            throw e;
        }
    }

    private void saveScreenshot(String name) throws Exception {
        Path directory = Paths.get("..", "screenshots", "task1");
        Files.createDirectories(directory);

        Path screenshot = directory.resolve(name + ".png");

        Files.copy(
                ((org.openqa.selenium.TakesScreenshot) driver)
                        .getScreenshotAs(org.openqa.selenium.OutputType.FILE)
                        .toPath(),
                screenshot,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );
    }
}
