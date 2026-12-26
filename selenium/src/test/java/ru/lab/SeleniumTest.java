package ru.lab;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SeleniumTest {

    WebDriver driver;
    final String URL = "https://old.vyatsu.ru";

    @Before
    public void setup() {
        driver = new ChromeDriver();
    }

    @Test
    public void titleTest() throws Throwable {
        try {
            driver.get(URL);

            String actualTitle = driver.getTitle();

            assertEquals("Официальный сайт ВятГУ", actualTitle);

            saveScreenshot("title_success");

        } catch (Throwable error) {
            saveScreenshot("title_failure");
            throw error;
        }
    }

    @Test
    public void educationalStandardsTest() throws Throwable {
        try {
            driver.get(URL);

            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(10));

            WebElement firstLi = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//*[@id='jsddm']/li[1]")
                    )
            );

            Actions action = new Actions(driver);
            action.moveToElement(firstLi).perform();

            WebElement targetMenuItem = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//*[@id='jsddm']/li[1]//ul/li[contains(., 'Образовательные стандарты')]")
                    )
            );

            targetMenuItem.click();

            wait.until(ExpectedConditions.urlContains("eduStandarts"));

            wait.until(
                    ExpectedConditions.titleContains("Образовательные стандарты")
            );

            assertTrue(driver.getCurrentUrl().contains("eduStandarts"));

            saveScreenshot("education_standards_success");

        } catch (Throwable error) {
            saveScreenshot("education_standards_failure");
            throw error;
        }
    }

        @Test
    public void searchTest() throws Throwable {
        try {
            driver.get(URL);

            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(10));

            WebElement searchField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.name("query")
                    )
            );

            searchField.sendKeys("отпуск");
            searchField.submit();

            wait.until(ExpectedConditions.urlContains("/search/"));

            wait.until(
                    ExpectedConditions.numberOfElementsToBeMoreThan(
                            By.cssSelector("h4 a"), 0
                    )
            );

            assertTrue(
                    driver.findElements(By.cssSelector("h4 a")).size() > 0
            );

            saveScreenshot("search_success");

        } catch (Throwable error) {
            saveScreenshot("search_failure");
            throw error;
        }
    }

    private void saveScreenshot(String name) {
        try {
            Path directory = Paths.get("..", "screenshots", "task1");
            Files.createDirectories(directory);

            Path screenshot = directory.resolve(name + ".png");

            Files.copy(
                    ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(),
                    screenshot,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Скриншот сохранён: " + screenshot);

        } catch (Exception error) {
            System.out.println("Не удалось сохранить скриншот: " + error.getMessage());
        }
    }

    @After
    public void quit() {
        if (driver != null) {
            driver.quit();
        }
    }
}
