package ru.lab;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.Assert.assertEquals;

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
