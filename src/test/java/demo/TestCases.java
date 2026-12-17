package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.logging.Level;


import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;
    Wrappers wrappers;

    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in
     * instructions
     */

    @Test
    public void testCase01() throws IOException {
        System.out.println("Starting test case 1");
        wrappers.openUrl("https://www.scrapethissite.com/pages/");
        wrappers.click(By.linkText("Hockey Teams: Forms, Searching and Pagination"));

        By rows = By.cssSelector("tr.team");
        ArrayList<LinkedHashMap<String, Object>> teams = new ArrayList<>();

        for (int page = 1; page <= 4; page++) {
            List<WebElement> teamRows = wrappers.findAll(rows);

            for (WebElement row : teamRows) {
                String pctText = wrappers.getText(row, By.cssSelector("td.pct"));

                if (Double.parseDouble(pctText) < 0.40) {
                    LinkedHashMap<String, Object> team = new LinkedHashMap<>();
                    team.put("epochTime", System.currentTimeMillis() / 1000);
                    team.put("teamName", wrappers.getText(row, By.cssSelector("td.name")));
                    team.put("year", Integer.parseInt(
                            wrappers.getText(row, By.cssSelector("td.year"))));
                    team.put("winPercentage", Double.parseDouble(pctText));
                    teams.add(team);
                }
            }

            if (page < 4) {
                wrappers.goToNextPage(By.cssSelector("a[aria-label='Next']"), rows);
            }
        }

        Assert.assertFalse(teams.isEmpty(), "No teams were collected");

        File output = new File("hockey-team-data.json");
        wrappers.writeJson(teams, output);
        Assert.assertTrue(output.length() > 0, "JSON file is empty");
        System.out.println("Test case 1 completed successfully");
    }

    @Test
    public void testCase02() throws IOException {
        System.out.println("Starting test case 2");
        wrappers.openUrl("https://www.scrapethissite.com/pages/");
        wrappers.click(By.partialLinkText("Oscar Winning Films"));

        // Read the year labels first, as text
        List<String> years = new ArrayList<>();
        for (WebElement link : wrappers.findAll(By.cssSelector("a.year-link"))) {
            years.add(link.getText().trim());
        }

        By rows = By.cssSelector("tr.film");
        ArrayList<LinkedHashMap<String, Object>> movies = new ArrayList<>();

        for (String year : years) {
            List<WebElement> films = wrappers.clickAndLoad(By.linkText(year), rows);

            for (WebElement film : films.subList(0, Math.min(5, films.size()))) {
                boolean isWinner = wrappers.hasElement(film, By.cssSelector("td.film-best-picture i"));

                LinkedHashMap<String, Object> movie = new LinkedHashMap<>();
                movie.put("epochTime", System.currentTimeMillis() / 1000);
                movie.put("year", Integer.parseInt(year));
                movie.put("title", wrappers.getText(film, By.cssSelector("td.film-title")));
                movie.put("nomination", Integer.parseInt(
                        wrappers.getText(film, By.cssSelector("td.film-nominations"))));
                movie.put("awards", Integer.parseInt(
                        wrappers.getText(film, By.cssSelector("td.film-awards"))));
                movie.put("isWinner", isWinner);
                movies.add(movie);
            }
        }

        System.out.println("Test case 2 completed successfully");
        File output = new File("output", "oscar-winner-data.json");
        wrappers.writeJson(movies, output);

        Assert.assertTrue(output.exists(), "JSON file is not present");
        Assert.assertFalse(movies.isEmpty(), "No movies were collected");
        Assert.assertTrue(output.length() > 0, "JSON file is empty");
    }


    /*
     * Do not change the provided methods unless necessary, they will help in
     * automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        wrappers = new Wrappers(driver);
    }

    @AfterTest
    public void endTest() {
        
        driver.quit();

    }
}