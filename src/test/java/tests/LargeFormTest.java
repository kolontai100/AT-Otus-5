package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;

public class LargeFormTest {

    private static final Logger log = LogManager.getLogger(LargeFormTest.class);

    private WebDriver driver;

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        log.info("Запускаю Chrome");
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @AfterEach
    public void tearDown() {
        driver.quit();
    }

    @Test
    public void largeFormShowsAllSubmittedData() {
        String email = System.getProperty("email");
        String password = System.getProperty("password");
        String passwordConfirm = System.getProperty("passwordConfirm");
        String baseUrl = System.getProperty("baseUrl", "https://the-internet.herokuapp.com");

        if (email == null || password == null || passwordConfirm == null) {
            Assertions.fail("Задайте свойства -Demail, -Dpassword, -DpasswordConfirm");
        }

        log.info("Проверяю совпадение пароля и подтверждения");
        Assertions.assertEquals(password, passwordConfirm, "Пароль и подтверждение не совпадают");

        log.info("Открываю страницу large form: {}", baseUrl);
        driver.get(baseUrl + "/large_form");

        log.info("Секция Account");
        driver.findElement(By.id("first-name")).sendKeys("Иван");
        driver.findElement(By.id("last-name")).sendKeys("Петров");
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys(password);
        driver.findElement(By.name("nickname")).sendKeys("vanya");

        log.info("Секция Details");
        driver.findElement(By.id("birthday")).sendKeys("15.08.1990");
        driver.findElement(By.name("age")).sendKeys("33");

        Select country = new Select(driver.findElement(By.id("country")));
        country.selectByVisibleText("Germany");

        Select languages = new Select(driver.findElement(By.cssSelector("select[name='languages[]']")));
        languages.selectByVisibleText("English");
        languages.selectByVisibleText("German");

        driver.findElement(By.id("bio")).sendKeys("Люблю тестирование");

        log.info("Секция Preferences");
        driver.findElement(By.cssSelector("input[name='contact'][value='email']")).click();
        driver.findElement(By.cssSelector("input.interest[value='testing']")).click();
        driver.findElement(By.cssSelector("input.interest[value='automation']")).click();

        log.info("Секция Terms");
        driver.findElement(By.id("terms")).click();

        log.info("Нажимаю Submit");
        driver.findElement(By.id("submit")).click();

        log.info("Проверяю вывод данных на странице");
        String tableText = driver.findElement(By.id("submitted-data")).getText();

        boolean allDisplayed = tableText.contains("Иван")
                && tableText.contains("Петров")
                && tableText.contains(email)
                && tableText.contains("vanya")
                && tableText.contains("1990-08-15")
                && tableText.contains("33")
                && tableText.contains("de")
                && tableText.contains("English")
                && tableText.contains("German")
                && tableText.contains("Люблю тестирование")
                && tableText.contains("email")
                && tableText.contains("testing, automation")
                && tableText.contains("accepted")
                && !tableText.contains(password);

        Assertions.assertTrue(allDisplayed, "Часть данных отсутствует или пароль виден");
    }
}