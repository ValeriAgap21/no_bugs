package common.extensions;

import api.models.CreateUserRequest;
import api.requests.steps.AdminSteps;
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
        UserSession annonantion = extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annonantion != null) {
            int userCount = annonantion.value();

            SessionStorage.clear();

            List<CreateUserRequest> users = new LinkedList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequest user = AdminSteps.createUser();
                users.add(user);
            }

            SessionStorage.addUsers(users);

            int authAsUser = annonantion.auth();

            if (authAsUser > 0) {
            BasePage.authAsUser(SessionStorage.getUser(authAsUser));
            }
        }
    }

    @Override
    public void afterEach(ExtensionContext extensionContext)  {
        SessionStorage.clear();
    }
}
