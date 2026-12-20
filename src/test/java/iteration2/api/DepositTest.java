package iteration2.api;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomData;
import api.requests.steps.DataBaseSteps;
import common.annotations.APIVersion;
import iteration1.api.BaseTest;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.DepositRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.requests.steps.DepositSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import java.util.stream.Stream;

import static api.models.comparison.AccountAssertions.accountBalanceIncreasedBy;
import static api.models.comparison.AccountAssertions.accountBalanceUnchanged;

public class DepositTest extends BaseTest {
    public static Stream<Arguments> amountForDepositValidData() {
        return Stream.of(
                // amount field validation
                Arguments.of(0.01),
                Arguments.of(4999.99),
                Arguments.of(5000));
    }

    @MethodSource("amountForDepositValidData")
    @ParameterizedTest
    public void userCanMakeDepositWithValidAmountTest(double balance) {
        CreateUserRequest userRequest = AdminSteps.createUser();

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(userRequest);

        AccountDao accountDaoBeforeDeposit = DataBaseSteps.getAccountByAccountNumber(accountBeforeDeposit.getAccountNumber());

        DaoAndModelAssertions.assertThat(accountBeforeDeposit, accountDaoBeforeDeposit).match();

        DepositSteps.makeDeposit(userRequest, accountBeforeDeposit.getId(), balance);

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(userRequest, accountBeforeDeposit.getId());

        accountBalanceIncreasedBy(softly, accountBeforeDeposit, accountAfterDeposit, balance);

        AccountDao accountDaoAfterDeposit = DataBaseSteps.getAccountByAccountNumber(accountAfterDeposit.getAccountNumber());

        accountBalanceIncreasedBy(softly, accountDaoBeforeDeposit, accountDaoAfterDeposit, balance);

        DaoAndModelAssertions.assertThat(accountAfterDeposit, accountDaoAfterDeposit).match();

    }


    public static Stream<Arguments> amountForDepositInvalidData() {
        return Stream.of(
                // amount field validation
                Arguments.of(0, "Deposit amount must be at least 0.01"),
                Arguments.of(-1, "Deposit amount must be at least 0.01"),
                Arguments.of(5000.01, "Deposit amount cannot exceed 5000"));
    }

    public static Stream<Arguments> amountForDepositInvalidDataDBVersion() {
        return Stream.of(
                // amount field validation
                Arguments.of(0, "Invalid account or amount"),
                Arguments.of(-1, "Invalid account or amount"),
                Arguments.of(5000.01, "Deposit amount exceeds the 5000 limit"));
    }

    @APIVersion("with_database_with_fix")
    @MethodSource("amountForDepositInvalidDataDBVersion")
    @ParameterizedTest
    public void userCanNotMakeDepositWithInvalidAmountTest(double balance, String error) {
        CreateUserRequest userRequest = AdminSteps.createUser();

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(userRequest);

        AccountDao accountDaoBeforeDeposit = DataBaseSteps.getAccountByAccountNumber(accountBeforeDeposit.getAccountNumber());

        DaoAndModelAssertions.assertThat(accountBeforeDeposit, accountDaoBeforeDeposit).match();

        DepositSteps.makeInvalidDeposit(userRequest, accountBeforeDeposit.getId(), balance, error);

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(userRequest, accountBeforeDeposit.getId());

        accountBalanceUnchanged(softly, accountBeforeDeposit, accountAfterDeposit);

        AccountDao accountDaoAfterDeposit = DataBaseSteps.getAccountByAccountNumber(accountAfterDeposit.getAccountNumber());

        accountBalanceUnchanged(softly, accountDaoBeforeDeposit, accountDaoAfterDeposit);

        DaoAndModelAssertions.assertThat(accountBeforeDeposit, accountDaoAfterDeposit).match();

    }


    @Test
    public void userCanNotMakeDepositWithNullAmountTest() {

        CreateUserRequest userRequest = AdminSteps.createUser();

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(userRequest);

        AccountDao accountDaoBeforeDeposit = DataBaseSteps.getAccountByAccountNumber(accountBeforeDeposit.getAccountNumber());

        DaoAndModelAssertions.assertThat(accountBeforeDeposit, accountDaoBeforeDeposit).match();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountBeforeDeposit.getId())
                .balance(null)
                .build();

            new CrudRequester(
                    RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                    Endpoint.DEPOSIT,
                    ResponseSpecs.requestReturnsBadRequest())
                    .post(depositRequest);

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(userRequest, accountBeforeDeposit.getId());

        accountBalanceUnchanged(softly, accountBeforeDeposit, accountAfterDeposit);

        AccountDao accountDaoAfterDeposit = DataBaseSteps.getAccountByAccountNumber(accountAfterDeposit.getAccountNumber());

        accountBalanceUnchanged(softly, accountDaoBeforeDeposit, accountDaoAfterDeposit);

        DaoAndModelAssertions.assertThat(accountAfterDeposit, accountDaoAfterDeposit).match();
    }

    @Test
    public void userCanNotMakeDepositToAnotherUsersAccountTest() {

        CreateUserRequest userRequest1 = AdminSteps.createUser();

        CreateUserRequest userRequest2 = AdminSteps.createUser();

        AccountResponse accountBeforeDepositForUser1 = AccountSteps.createAccount(userRequest1);

        AccountResponse accountBeforeDepositForUser2 = AccountSteps.createAccount(userRequest2);

        AccountDao accountDaoBeforeDepositForUser1 = DataBaseSteps.getAccountByAccountNumber(accountBeforeDepositForUser1.getAccountNumber());

        DaoAndModelAssertions.assertThat(accountBeforeDepositForUser1, accountDaoBeforeDepositForUser1).match();

        AccountDao accountDaoBeforeDepositForUser2 = DataBaseSteps.getAccountByAccountNumber(accountBeforeDepositForUser2.getAccountNumber());

        DaoAndModelAssertions.assertThat(accountBeforeDepositForUser2, accountDaoBeforeDepositForUser2).match();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountBeforeDepositForUser2.getId())
                .balance(RandomData.getValidDepositAmount())
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest1.getUsername(), userRequest1.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsForbidden(
                        "Unauthorized access to account"))
                .post(depositRequest);

        AccountResponse accountAfterDepositForUser1 = AccountSteps.getAccounts(userRequest1, accountBeforeDepositForUser1.getId());

        accountBalanceUnchanged(softly, accountBeforeDepositForUser1, accountAfterDepositForUser1);

        AccountResponse accountAfterDepositForUser2 = AccountSteps.getAccounts(userRequest2, accountBeforeDepositForUser2.getId());

        accountBalanceUnchanged(softly, accountBeforeDepositForUser2, accountAfterDepositForUser2);

        AccountDao accountDaoAfterDepositForUser1 = DataBaseSteps.getAccountByAccountNumber(accountBeforeDepositForUser1.getAccountNumber());

        accountBalanceUnchanged(softly, accountDaoBeforeDepositForUser1, accountDaoAfterDepositForUser1);

        DaoAndModelAssertions.assertThat(accountAfterDepositForUser1, accountDaoAfterDepositForUser1).match();

        AccountDao accountDaoAfterDepositForUser2 = DataBaseSteps.getAccountByAccountNumber(accountBeforeDepositForUser2.getAccountNumber());

        accountBalanceUnchanged(softly, accountDaoBeforeDepositForUser2, accountDaoAfterDepositForUser2);

        DaoAndModelAssertions.assertThat(accountAfterDepositForUser2, accountDaoAfterDepositForUser2).match();
    }

    @Test
    public void userCanNotMakeDepositToNonExistingAccountTest() {

        int nonExistingAccountId = 99999;

        CreateUserRequest userRequest = AdminSteps.createUser();

        AccountDao accountDaoBeforeDeposit = DataBaseSteps.getAccountById((long) nonExistingAccountId);

        DaoAndModelAssertions.assertThat(null, accountDaoBeforeDeposit).doesNotExist();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(nonExistingAccountId)
                .balance(RandomData.getValidDepositAmount())
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsForbidden(
                        "Unauthorized access to account"))
                .post(depositRequest);

        AccountDao accountDaoAfterDeposit = DataBaseSteps.getAccountById((long) nonExistingAccountId);

        DaoAndModelAssertions.assertThat(null, accountDaoAfterDeposit).doesNotExist();

        // impossible to check with GET nonExistingAccount
}
}
