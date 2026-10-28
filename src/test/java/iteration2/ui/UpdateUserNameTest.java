package iteration2.ui;

import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.ProfileResponse;
import api.models.UpdateProfileRequest;
import api.requests.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.EditProfilePage;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdateUserNameTest extends BaseUiTest {

    @Test
    @UserSession
    public void userCanUpdateNameOnValidFormatTest() {
        UserSteps userSteps = SessionStorage.getSteps();

        String name = RandomModelGenerator
                .generate(UpdateProfileRequest.class)
                .getName();

       new EditProfilePage().open().waitForProfileRequests().checkHeader()
               .editName(name)
              .checkAlertMessageAndAccept(BankAlert.NAME_UPDATED_SUCCESSFULLY.getMessage())
              .goToTheDashboardPage().checkWelcomeText(name);

          ProfileResponse profileAfterUpdate = userSteps.getProfile();

         assertThat(profileAfterUpdate.getName())
                 .isEqualTo(name);

    }

    @Test
    @UserSession
    public void userCanNotUpdateNameWithEmptyFieldTest() {

        UserSteps userSteps = SessionStorage.getSteps();

        new EditProfilePage().open().checkHeader()
                .editName()
                .checkAlertMessageAndAccept(BankAlert.ENTER_A_VALID_NAME.getMessage());

        ProfileResponse profileName = userSteps.getProfile();

        assertThat(profileName.getName())
                .isNull();

    }

    @Test
    @UserSession
    public void userCanNotUpdateNameWithInvalidDataTest() {

        UserSteps userSteps = SessionStorage.getSteps();

        String name = RandomData.getInvalidName();

        new EditProfilePage().open().waitForProfileRequests().checkHeader()
                .editName(name)
                .checkAlertMessageAndAccept(BankAlert.NAME_MUST_CONTAIN_TWO_WORDS_WITH_LETTER_ONLY.getMessage());

        ProfileResponse profileName = userSteps.getProfile();

        assertThat(profileName.getName())
                .isNull();

    }
}
