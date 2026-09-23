package iteration1;

import generators.RandomData;
import models.AccountResponse;
import models.CreateUserRequest;
import models.UserRole;
import org.junit.jupiter.api.Test;
import requests.AdminCreateUserRequester;
import requests.CreateAccountRequester;
import requests.GetAccountsRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.util.List;

public class CreateAccountTest extends BaseTest {
    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        AccountResponse createdAccount = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        List<AccountResponse> accounts = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse actualAccount = accounts.stream()
                .filter(account -> account.getId().equals(createdAccount.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(actualAccount.getId())
                .isEqualTo(createdAccount.getId());

        softly.assertThat(actualAccount.getAccountNumber())
                .isEqualTo(createdAccount.getAccountNumber());

        softly.assertThat(actualAccount.getBalance())
                .isEqualTo(createdAccount.getBalance());
    }
}
