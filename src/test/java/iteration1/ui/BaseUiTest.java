package iteration1.ui;

import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.screenshot;

import api.models.CreateUserRequest;
import api.specs.RequestSpecs;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.logevents.SelenideLogger;
import common.extensions.AdminSessionExtension;
import common.extensions.BrowserMatchExtension;
import common.extensions.UserSessionExtension;
import common.listeners.ScreenshotListener;
import io.qameta.allure.selenide.AllureSelenide;
import iteration1.api.BaseTest;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(AdminSessionExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(BrowserMatchExtension.class)
public class BaseUiTest extends BaseTest {
  @BeforeAll
  public static void setupSelenoid() {
    if (WebDriverRunner.hasWebDriverStarted()) {
      Selenide.closeWebDriver();
    }

    Configuration.remote = api.configs.Config.getProperty("uiRemote");
    Configuration.baseUrl = api.configs.Config.getProperty("uiBaseUrl");
    Configuration.browserSize = api.configs.Config.getProperty("BrowserSize");
    Configuration.browser = api.configs.Config.getProperty("Browser");
    SelenideLogger.addListener("AllureSelenide", new ScreenshotListener()
            .screenshots(true)
            .savePageSource(true));

    Configuration.browserCapabilities.setCapability(
        "selenoid:options", Map.of("enableVNC", true, "enableLog", true));
  }

  public void authAsUser(String username, String password) {
    Selenide.open("/");
    String userAuthHeader = RequestSpecs.getUserAuthHeader(username, password);
    executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);
  }

  public void authAsUser(CreateUserRequest createUserRequest) {
    authAsUser(createUserRequest.getUsername(), createUserRequest.getPassword());
  }

  @AfterEach
  public void closeBrowser() {
    Selenide.closeWebDriver();
  }
}
