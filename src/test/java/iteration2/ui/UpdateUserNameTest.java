package iteration2.ui;

import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.ProfileResponse;
import api.models.UpdateProfileRequest;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.steps.AdminSteps;
import api.requests.steps.ProfileSteps;
import ui.pages.BankAlert;
import ui.pages.EditProfilePage;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdateUserNameTest extends BaseUiTest {

    @Test
    public void userCanUpdateNameOnValidFormatTest() {
        String name = RandomModelGenerator
                .generate(UpdateProfileRequest.class)
                .getName();

        CreateUserRequest user = AdminSteps.createUser();

       authAsUser(user);

       new EditProfilePage().open().checkHeader()
               .editName(name)
               .checkAlertMessageAndAccept(BankAlert.NAME_UPDATED_SUCCESSFULLY.getMessage())
               .goToTheDashboardPage().checkWelcomeText(name);

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(user);

        assertThat(profileAfterUpdate.getName())
                .isEqualTo(name);

    }

    @Test
    public void userCanNotUpdateNameWithEmptyFieldTest() {

        CreateUserRequest user = AdminSteps.createUser();

        authAsUser(user);

        new EditProfilePage().open().checkHeader()
                .editName()
                .checkAlertMessageAndAccept(BankAlert.ENTER_A_VALID_NAME.getMessage());

        ProfileResponse profileName = ProfileSteps.getProfile(user);

        assertThat(profileName.getName())
                .isNull();

    }

    @Test
    public void userCanNotUpdateNameWithInvalidDataTest() {

        CreateUserRequest user = AdminSteps.createUser();

        authAsUser(user);

        String name = RandomData.getInvalidName();

        new EditProfilePage().open().checkHeader()
                .editName(name)
                .checkAlertMessageAndAccept(BankAlert.NAME_MUST_CONTAIN_TWO_WORDS_WITH_LETTER_ONLY.getMessage());

        ProfileResponse profileName = ProfileSteps.getProfile(user);

        assertThat(profileName.getName())
                .isNull();

    }
}
