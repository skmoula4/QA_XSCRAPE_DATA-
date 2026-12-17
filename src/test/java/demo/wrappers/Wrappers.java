package demo.wrappers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.json.Json;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    private  final int CAPTCHA_PAUSE_MS = 30000;
    private   WebDriver driver;
    private  WebDriverWait wait;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public  void openUrl(String url) {
        driver.get(url);
        pauseForCaptcha();
    }

    public  void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        pauseForCaptcha();
    }

    public List<WebElement> findAll(By locator) {
        return wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, 0));
    }

    public String getText(WebElement parent, By locator) {
        return parent.findElement(locator).getText().trim();
    }

    // Clicks a pagination button and waits for the old rows to be replaced
    public void goToNextPage(By nextButton, By rows) {
        WebElement oldRow = findAll(rows).get(0);
        click(nextButton);
        wait.until(ExpectedConditions.stalenessOf(oldRow));
    }

    // For links that reload the table without reloading the page
    public List<WebElement> clickAndLoad(By link, By rows) {
        List<WebElement> oldRows = driver.findElements(rows);
        click(link);
        if (!oldRows.isEmpty()) {
            wait.until(ExpectedConditions.stalenessOf(oldRows.get(0)));
        }
        return findAll(rows);
    }

    public boolean hasElement(WebElement parent, By locator) {
        return !parent.findElements(locator).isEmpty();
    }

    public void writeJson(Object data, File file) throws IOException {
        File folder = file.getParentFile();
        if (folder != null) {
            folder.mkdirs();
        }
        new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(file, data);
    }

    // Sleeps only if the page mentions a captcha, so you can solve it by hand
    public  void pauseForCaptcha() {
        if (driver.getPageSource().toLowerCase().contains("captcha")) {
            System.out.println("Captcha detected. Solve it in the browser.");
            try {
                Thread.sleep(CAPTCHA_PAUSE_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

}
