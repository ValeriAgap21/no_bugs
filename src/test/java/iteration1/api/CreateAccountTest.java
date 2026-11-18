package iteration1.api;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.requests.steps.DataBaseSteps;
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

       AccountDao accountDao = DataBaseSteps.getAccountByAccountNumber(createdAccount.getAccountNumber());

        DaoAndModelAssertions.assertThat(createdAccount, accountDao).match();
    }
}
