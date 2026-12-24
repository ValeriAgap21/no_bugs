package iteration2.ui;

import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.UpdateProfileRequest;
import common.annotations.UserSession;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.EditProfilePage;

public class UpdateUserNameTest extends BaseUiTest {

  @Test
  @UserSession
  @Disabled("Bug: profile name is not persisted after successful update")
  public void userCanUpdateNameOnValidFormatTest() {

    String name = RandomModelGenerator.generate(UpdateProfileRequest.class).getName();

    new EditProfilePage()
        .open()
        .waitForProfileRequests()
        .checkHeader()
        .editName(name)
        .checkAlertMessageAndAccept(BankAlert.NAME_UPDATED_SUCCESSFULLY.getMessage())
        .checkProfileNameOnApiLevel(name)
        .goToTheDashboardPage()
        .checkWelcomeText(name);
  }

  @Test
  @UserSession
  public void userCanNotUpdateNameWithEmptyFieldTest() {

    new EditProfilePage()
        .open()
        .checkHeader()
        .editName()
        .checkAlertMessageAndAccept(BankAlert.ENTER_A_VALID_NAME.getMessage())
        .checkProfileNameIsNullOnApiLevel();
  }

  @Test
  @UserSession
  public void userCanNotUpdateNameWithInvalidDataTest() {

    String name = RandomData.getInvalidName();

    new EditProfilePage()
        .open()
        .waitForProfileRequests()
        .checkHeader()
        .editName(name)
        .checkAlertMessageAndAccept(
            BankAlert.NAME_MUST_CONTAIN_TWO_WORDS_WITH_LETTER_ONLY.getMessage())
        .checkProfileNameIsNullOnApiLevel();
  }
}
