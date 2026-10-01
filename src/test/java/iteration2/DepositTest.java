package iteration2;

import generators.RandomData;
import iteration1.BaseTest;
import models.AccountResponse;
import models.CreateUserRequest;
import models.DepositRequest;
import models.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.AdminCreateUserRequester;
import requests.CreateAccountRequester;
import requests.DepositRequester;
import requests.GetAccountsRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.util.List;
import java.util.stream.Stream;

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
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        AccountResponse accountBeforeDeposit = new CreateAccountRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountBeforeDeposit.getId())
                .balance(balance)
                .build();

        new DepositRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest);

        List<AccountResponse> accounts = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterDeposit = accounts.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeDeposit.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance() + balance);

    }


    public static Stream<Arguments> amountForDepositInvalidData() {
        return Stream.of(
                // amount field validation
                Arguments.of(0, "Deposit amount must be at least 0.01"),
                Arguments.of(-1, "Deposit amount must be at least 0.01"),
                Arguments.of(5000.01, "Deposit amount cannot exceed 5000"));
    }

    @MethodSource("amountForDepositInvalidData")
    @ParameterizedTest
    public void userCanNotMakeDepositWithInvalidAmountTest(double balance, String error) {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        AccountResponse accountBeforeDeposit = new CreateAccountRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountBeforeDeposit.getId())
                .balance(balance)
                .build();

        new DepositRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponseSpecs.requestReturnsBadRequest(error))
                .post(depositRequest);

        List<AccountResponse> accounts = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterDeposit = accounts.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeDeposit.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());

    }

    @Test
    public void userCanNotMakeDepositWithNullAmountTest() {

        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        AccountResponse accountBeforeDeposit  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountBeforeDeposit.getId())
                .balance(null)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsBadRequest())
                .post(depositRequest);

        List<AccountResponse> accounts = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterDeposit = accounts.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeDeposit.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());

    }

    @Test
    public void userCanNotMakeDepositToAnotherUsersAccountTest() {

        CreateUserRequest userRequest1 = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest1);

        CreateUserRequest userRequest2 = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest2);

        AccountResponse accountBeforeDepositForUser1  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        userRequest1.getUsername(),
                        userRequest1.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        AccountResponse accountBeforeDepositForUser2  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        userRequest2.getUsername(),
                        userRequest2.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountBeforeDepositForUser2.getId())
                .balance(RandomData.getValidDepositAmount())
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        userRequest1.getUsername(),
                        userRequest1.getPassword()),
                ResponseSpecs.requestReturnsForbidden(
                        "Unauthorized access to account"))
                .post(depositRequest);

        List<AccountResponse> accountsForUser1 = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest1.getUsername(),
                        userRequest1.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterDepositForUser1 = accountsForUser1.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeDepositForUser1.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterDepositForUser1.getBalance())
                .isEqualTo(accountBeforeDepositForUser1.getBalance());

        List<AccountResponse> accountsForUser2 = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest2.getUsername(),
                        userRequest2.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterDepositForUser2 = accountsForUser2.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeDepositForUser2.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterDepositForUser2.getBalance())
                .isEqualTo(accountBeforeDepositForUser2.getBalance());

    }

    @Test
    public void userCanNotMakeDepositToNonExistingAccountTest() {

        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(99999)
                .balance(RandomData.getValidDepositAmount())
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsForbidden(
                        "Unauthorized access to account"))
                .post(depositRequest);

        // impossible to check with GET nonExistingAccount
}
}
