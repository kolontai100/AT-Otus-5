package scenarios;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;

public class LargeForm {

    private static final Logger log = LogManager.getLogger(LargeForm.class);

    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Укажите три параметра: email, пароль и подтверждение");
            return;
        }
        String email = args[0];
        String password = args[1];
        String passwordConfirm = args[2];

        if (!password.equals(passwordConfirm)) {
            System.out.println("ТЕСТ ПРОВАЛЕН: пароль и подтверждение не совпадают");
            return;
        }
        log.info("Пароль и подтверждение совпадают, продолжаю");

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        try {
            log.info("Открываю страницу large form");
            driver.get("https://the-internet.herokuapp.com/large_form");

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

            if (allDisplayed) {
                log.info("Проверка пройдена: все данные отображаются, пароль скрыт");
                System.out.println("ТЕСТ ПРОЙДЕН: все данные выведены, пароль замаскирован");
            } else {
                System.out.println("ТЕСТ ПРОВАЛЕН: часть данных отсутствует или пароль виден");
            }

        } finally {
            driver.quit();
        }
    }
}