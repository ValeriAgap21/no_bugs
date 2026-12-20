package common.extensions;

import static common.utils.RepeatUtils.repeat;

import api.generators.RandomData;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.requests.steps.AdminSteps;
import api.requests.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import java.util.LinkedList;
import java.util.List;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

public class UserSessionExtension implements BeforeEachCallback, AfterEachCallback {
  @Override
  public void beforeEach(ExtensionContext extensionContext) throws Exception {
    // Step 1: check that tests has annotation UserSession
    UserSession annotation =
        extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);
    if (annotation != null) {
      int userCount = annotation.value();
      int accountCount = annotation.accounts();
      int authAsUser = annotation.auth();

      SessionStorage.clear();

      List<CreateUserRequest> users = new LinkedList<>();

      repeat(userCount, () -> users.add(AdminSteps.createUser()));

      SessionStorage.addUsers(users);

      for (int i = 1; i <= userCount; i++) {
        int userIndex = i;
        UserSteps userSteps = SessionStorage.getSteps(userIndex);

        repeat(
            accountCount,
            () -> {
              AccountResponse account = userSteps.createAccount();

              if (annotation.deposit() && userIndex == authAsUser) {
                double deposit = RandomData.getValidDepositAmount();
                userSteps.makeDeposit(account.getId(), deposit);
                account = userSteps.getAccount(account.getId());
              }
              SessionStorage.addAccount(userIndex, account);
            });
      }

      if (authAsUser > 0) {
        BasePage.authAsUser(SessionStorage.getUser(authAsUser));
      }
    }
  }

  @Override
  public void afterEach(ExtensionContext extensionContext) {
    SessionStorage.clear();
  }
}
