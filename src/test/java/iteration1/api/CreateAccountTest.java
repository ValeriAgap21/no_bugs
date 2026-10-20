package iteration1.api;

import models.AccountResponse;
import models.CreateUserRequest;
import org.junit.jupiter.api.Test;
import requests.steps.AccountSteps;
import requests.steps.AdminSteps;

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
