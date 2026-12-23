package common.listeners;

import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.logevents.LogEvent;
import io.qameta.allure.Allure;
import io.qameta.allure.selenide.AllureSelenide;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;

public class ScreenshotListener extends AllureSelenide {

    @Override
    public void afterEvent(LogEvent event) {
        try {
            if (event.getStatus() == LogEvent.EventStatus.PASS
                    && WebDriverRunner.hasWebDriverStarted()) {

                byte[] screenshot =
                        ((TakesScreenshot) WebDriverRunner.getWebDriver())
                                .getScreenshotAs(OutputType.BYTES);

                Allure.addAttachment(
                        "Screenshot",
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png");
            }
        } catch (RuntimeException e) {
            System.err.println(
                    "Could not attach screenshot: " + e.getMessage());
        } finally {
            super.afterEvent(event);
        }
    }
}