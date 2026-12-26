package ru.lab;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import static org.junit.Assert.*;

public class OtzovikTest {

    private static final String URL = "https://otzovik.com/";

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(120));
    }

    @After
    public void quit() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void searchYandexMetroTest() throws Exception {
        try {
            driver.get(URL);

            WebElement searchField = wait.until(d -> {
                for (WebElement field : d.findElements(
                        By.id("header-search-input"))) {
                    if (field.isDisplayed() && field.isEnabled()) {
                        return field;
                    }
                }
                return null;
            });

            searchField.clear();
            searchField.sendKeys("Яндекс Метро");
            searchField.submit();

            WebElement result = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(
                                    "a.product-name[href*='yandeks_metro-prilozhenie_dlya_apple_ios']"
                            )
                    )
            );

            assertEquals(
                    "Яндекс. Метро - приложение для Apple iOS",
                    result.getText().trim()
            );

            saveScreenshot("search_yandex_metro_success");

        } catch (Throwable e) {
            saveScreenshot("search_yandex_metro_failure");
            throw e;
        }
    }

    @Test
    public void emptyReviewFormTest() throws Exception {
        try {
            driver.get(URL + "postreview.php");

            WebElement productField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("tproduct")
                    )
            );

            productField.clear();

            WebElement nextButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.id("noproduct")
                    )
            );

            nextButton.click();

            wait.until(
                    ExpectedConditions.textToBePresentInElementLocated(
                            By.tagName("body"),
                            "Укажите точное название объекта своего отзыва"
                    )
            );

            String result = driver.findElement(By.tagName("body")).getText();

            assertTrue(
                    "Не появилось сообщение об ошибке пустой формы",
                    result.contains(
                            "Укажите точное название объекта своего отзыва"
                    )
            );

            assertTrue(
                    driver.getCurrentUrl().contains("postreview.php")
            );

            saveScreenshot("empty_review_form_success");

        } catch (Throwable e) {
            saveScreenshot("empty_review_form_failure");
            throw e;
        }
    }

    private void saveScreenshot(String name) throws Exception {
        Path directory = Paths.get("..", "screenshots", "task2");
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
