package ui.pages;

import static com.codeborne.selenide.Selenide.$;

import api.requests.steps.ProfileSteps;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import common.storage.SessionStorage;
import java.time.Duration;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.WebDriverWait;

public class EditProfilePage extends BasePage<EditProfilePage> {

  private SelenideElement editProfileHeader = $(Selectors.byText("✏️ Edit Profile"));
  private SelenideElement nameField = $(Selectors.byAttribute("placeholder", "Enter new name"));
  private SelenideElement saveChangesButton = $(Selectors.byText("💾 Save Changes"));
  private SelenideElement home = $(Selectors.byText("🏠 Home"));

  @Override
  public String url() {
    return "/edit-profile";
  }

  public EditProfilePage checkHeader() {
    editProfileHeader.shouldBe(Condition.visible);
    return this;
  }

  public EditProfilePage editName(String name) {
    nameField.setValue(name);
    saveChangesButton.click();
    return this;
  }

  public EditProfilePage editName() {
    saveChangesButton.click();
    return this;
  }

  public UserDashboard goToTheDashboardPage() {
    home.click();
    return new UserDashboard();
  }

  public EditProfilePage waitForProfileRequests() {
    new WebDriverWait(WebDriverRunner.getWebDriver(), Duration.ofSeconds(10))
        .until(
            driver -> {
              JavascriptExecutor js = (JavascriptExecutor) driver;

              Long completedRequests =
                  (Long)
                      js.executeScript(
                          """
                    return performance.getEntriesByType('resource')
                        .filter(entry =>
                            entry.name.includes('/api/v1/customer/profile') &&
                            entry.responseEnd > 0
                        ).length;
                    """);

              return completedRequests >= 2;
            });

    return this;
  }

  public EditProfilePage checkProfileNameOnApiLevel(String expectedName) {

    ProfileSteps.checkProfileName(SessionStorage.getSteps(), expectedName);

    return this;
  }

  public EditProfilePage checkProfileNameIsNullOnApiLevel() {
    return checkProfileNameOnApiLevel(null);
  }
}
