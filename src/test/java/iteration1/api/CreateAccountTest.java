package iteration1.api;

import api.models.AccountResponse;
import api.models.CreateUserRequest;
import org.junit.jupiter.api.Test;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;

public class CreateAccountTest extends BaseTest {
    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequest userRequest = AdminSteps.createUser();

        AccountResponse createdAccount = AccountSteps.createAccount(userRequest);

        AccountResponse actualAccount = AccountSteps.getAccounts(userRequest, createdAccount.getId());

        softly.assertThat(actualAccount.getId())
                .isEqualTo(createdAccount.getId());

        softly.assertThat(actualAccount.getAccountNumber())
                .isEqualTo(createdAccount.getAccountNumber());

        softly.assertThat(actualAccount.getBalance())
                .isEqualTo(createdAccount.getBalance());
    }
}
