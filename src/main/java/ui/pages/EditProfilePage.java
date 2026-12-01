package ui.pages;

import api.requests.steps.ProfileSteps;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import common.storage.SessionStorage;

import static com.codeborne.selenide.Selenide.$;

public class EditProfilePage extends BasePage<EditProfilePage>{

    private SelenideElement editProfileHeader = $(Selectors.byText("✏\uFE0F Edit Profile"));
    private SelenideElement nameField = $(Selectors.byAttribute("placeholder", "Enter new name"));
    private SelenideElement saveChangesButton = $(Selectors.byText("\uD83D\uDCBE Save Changes"));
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

    public EditProfilePage checkProfileNameOnApiLevel(String expectedName) {

        ProfileSteps.checkProfileName(
                SessionStorage.getSteps(),
                expectedName
        );

        return this;
    }

    public EditProfilePage checkProfileNameIsNullOnApiLevel() {
        return checkProfileNameOnApiLevel(null);
    }

}
