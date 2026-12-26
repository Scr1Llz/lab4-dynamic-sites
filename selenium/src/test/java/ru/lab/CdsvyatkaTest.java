package ru.lab;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import static org.junit.Assert.*;

public class CdsvyatkaTest {

    private static final String URL = "https://m.cdsvyatka.com/";

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(120));
    }

    @After
    public void quit() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void routeAndBusTest() throws Exception {
        try {
            driver.get(URL);

            Select citySelect = new Select(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("id_CitySelect")
                    ))
            );
            citySelect.selectByValue("1");

            Select routeSelect = new Select(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("id_MarshSelect")
                    ))
            );
            routeSelect.selectByValue("1001");

            enableCheckbox("id_enablebus_checkbox");
            enableCheckbox("id_enable_scheme");
            enableCheckbox("id_enable_busstop");

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("id_buttonMap")
            )).click();

            wait.until(ExpectedConditions.urlContains("mobile_map.php"));

            WebElement busMarker = wait.until(d -> {
                for (WebElement marker : d.findElements(
                        By.cssSelector("#map .leaflet-canvas-icon")
                )) {
                    if (marker.isDisplayed()) {
                        return marker;
                    }
                }
                return null;
            });

            new Actions(driver)
                    .moveToElement(busMarker)
                    .click()
                    .perform();

            WebElement popup = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(".leaflet-popup-content")
                    )
            );

            String result = popup.getText();

            assertTrue(result.contains("Автобус по маршруту"));
            assertTrue(result.contains("№: 1"));
            assertTrue(result.contains("Модель:"));
            assertTrue(result.contains("Гос. номер:"));
            assertTrue(result.contains("Уровень комфорта:"));
            assertTrue(result.contains("Обслуживает:"));
            assertTrue(result.contains("Состояние: на линии"));

            saveScreenshot("route_and_bus_success");

        } catch (Throwable e) {
            saveScreenshot("route_and_bus_failure");
            throw e;
        }
    }

    @Test
    public void arrivalPredictionTest() throws Exception {
        try {
            driver.get(URL);

            Select citySelect = new Select(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("id_CitySelect")
                    ))
            );
            citySelect.selectByValue("1");

            Select routeSelect = new Select(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("id_MarshSelect")
                    ))
            );
            routeSelect.selectByValue("1001");

            Select stopSelect = new Select(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("id_StopSelect")
                    ))
            );
            stopSelect.selectByValue("181");

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("id_buttonPrediction")
            )).click();

            wait.until(ExpectedConditions.urlContains("prediction.php"));

            wait.until(ExpectedConditions.titleContains(
                    "Прогноз по остановке"
            ));

            wait.until(ExpectedConditions.textToBePresentInElementLocated(
                    By.tagName("body"),
                    "Ипподром"
            ));

            WebElement table = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.tagName("table")
                    )
            );

            String result = table.getText();

            wait.until(d -> d.findElement(By.tagName("table"))
                    .getText().contains("А1 авт."));

            result = table.getText();

            assertTrue(result.contains("Маршрут"));
            assertTrue(result.contains("Через"));
            assertTrue(result.contains("В сторону остановки"));
            assertTrue(result.contains("Гос. номер"));
            assertTrue(result.contains("А1 авт."));
            assertTrue(result.contains("Инфекционная больница"));
            assertTrue(
                    result.matches("(?s).*\\d+(?:[,.]\\d+)?\\s*мин\\..*")
            );

            assertTrue(driver.getTitle().contains(
                    "Прогноз по остановке"
            ));

            saveScreenshot("arrival_prediction_success");

        } catch (Throwable e) {
            saveScreenshot("arrival_prediction_failure");
            throw e;
        }
    }

    private void enableCheckbox(String id) {
        WebElement checkbox = wait.until(
                ExpectedConditions.elementToBeClickable(By.id(id))
        );

        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

    private void saveScreenshot(String name) throws Exception {
        Path directory = Paths.get("..", "screenshots", "task3");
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
