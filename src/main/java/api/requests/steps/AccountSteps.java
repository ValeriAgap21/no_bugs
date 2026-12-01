package api.requests.steps;

import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.comparison.AccountAssertions;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

public class AccountSteps {

   public static AccountResponse createAccount(CreateUserRequest userRequest) {
    return new ValidatedCrudRequester<AccountResponse>
            (RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
            Endpoint.ACCOUNTS,
            ResponseSpecs.entityWasCreated())
            .post();
    }

    public static AccountResponse getAccounts(CreateUserRequest userRequest, Integer id) {
        List<AccountResponse> accounts = new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.CUSTOMER_ACCOUNTS,
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        return accounts.stream()
                .filter(account ->
                        account.getId().equals((id)))
                .findFirst()
                .orElseThrow();
    }

    public static void checkBalanceIncreasedBy(
            UserSteps userSteps,
            AccountResponse accountBefore,
            double amount
    ) {
        AccountResponse accountAfter =
                userSteps.getAccount(accountBefore.getId());

        SoftAssertions.assertSoftly(softly ->
                AccountAssertions.accountBalanceIncreasedBy(
                        softly, accountBefore, accountAfter, amount
                )
        );
    }

    public static void checkBalanceDecreasedBy(
            UserSteps userSteps,
            AccountResponse accountBefore,
            double amount
    ) {
        AccountResponse accountAfter =
                userSteps.getAccount(accountBefore.getId());

        SoftAssertions.assertSoftly(softly ->
                AccountAssertions.accountBalanceDecreasedBy(
                        softly, accountBefore, accountAfter, amount
                )
        );
    }

    public static void checkBalanceUnchanged(
            UserSteps userSteps,
            AccountResponse accountBefore
    ) {
        AccountResponse accountAfter =
                userSteps.getAccount(accountBefore.getId());

        SoftAssertions.assertSoftly(softly ->
                AccountAssertions.accountBalanceUnchanged(
                        softly, accountBefore, accountAfter
                )
        );
    }
}
