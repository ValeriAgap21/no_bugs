package api.requests.steps;

import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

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
}
