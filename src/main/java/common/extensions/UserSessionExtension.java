package common.extensions;

import api.generators.RandomData;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.requests.steps.AdminSteps;
import api.requests.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import java.util.LinkedList;
import java.util.List;

public class UserSessionExtension implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        //Step 1: check that tests has annotation UserSession
        UserSession annotation = extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation != null) {
            int userCount = annotation.value();
            int accountCount = annotation.accounts();
            int authAsUser = annotation.auth();

            SessionStorage.clear();

            List<CreateUserRequest> users = new LinkedList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequest user = AdminSteps.createUser();
                users.add(user);
            }

            SessionStorage.addUsers(users);

            for (int i = 1; i <= userCount; i++) {

                UserSteps userSteps = SessionStorage.getSteps(i);

                for (int j = 0; j < accountCount; j++) {

                    AccountResponse account = userSteps.createAccount();

                    if (annotation.deposit() && i == authAsUser) {
                        double deposit = RandomData.getValidDepositAmount();
                        userSteps.makeDeposit(account.getId(), deposit);
                        account = userSteps.getAccount(account.getId());
                    }

                    SessionStorage.addAccount(i, account);
                }
            }

            BasePage.authAsUser(SessionStorage.getUser(authAsUser));
        }
    }

    @Override
    public void afterEach(ExtensionContext extensionContext)  {
        SessionStorage.clear();
    }
}
