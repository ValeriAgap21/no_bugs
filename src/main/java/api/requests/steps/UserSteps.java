package api.requests.steps;

import api.models.*;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import common.helpers.StepLogger;

import java.util.List;

public class UserSteps {
    private String username;
    private String password;

    public UserSteps(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public List<AccountResponse> getAllAccounts() {
        return new ValidatedCrudRequester<AccountResponse>(
                RequestSpecs.authAsUser(username, password),
                Endpoint.CUSTOMER_ACCOUNTS,
                ResponseSpecs.requestReturnsOK()).getAll(AccountResponse[].class);
    }

    public AccountResponse createAccount() {
        return new ValidatedCrudRequester<AccountResponse>(
        RequestSpecs.authAsUser(username, password),
                        Endpoint.ACCOUNTS,
                        ResponseSpecs.entityWasCreated())
                .post();
    }

    public AccountResponse getAccount(Integer id) {
        return getAllAccounts().stream()
                .filter(account ->
                        account.getId().equals((id)))
                .findFirst()
                .orElseThrow();
    }

    public ProfileResponse getProfile() {
        return new CrudRequester(
                RequestSpecs.authAsUser(username, password),
                Endpoint.CUSTOMER_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);
    }

    public void makeDeposit(Integer id, Double balance) {

        DepositRequest depositRequest = DepositRequest.builder()
                .id(id)
                .balance(balance)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(username, password),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest);
    }

    public void makeTransfer(Integer senderAccountId, Integer receiverAccountId, double amount) {

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(username, password),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);
    }
    public TransferResponse transferWithFraudCheck(
            Integer senderAccountId,
            Integer receiverAccountId,
            double amount) {

        return StepLogger.log(
                "Transfer " + amount + " from account " +
                        senderAccountId + " to account " + receiverAccountId,
                () -> {
                    TransferRequest request = TransferRequest.builder()
                            .senderAccountId(senderAccountId)
                            .receiverAccountId(receiverAccountId)
                            .amount(amount)
                            .description("Test transfer with fraud check")
                            .build();

                    return new ValidatedCrudRequester<TransferResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.TRANSFER_WITH_FRAUD_CHECK,
                            ResponseSpecs.requestReturnsOK())
                            .post(request);
                }
        );
    }

    public void makeDepositWithFraudCheck(
            Integer accountId,
            Double amount) {

        DepositWithFraudCheckRequest depositRequest =
                DepositWithFraudCheckRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build();

        new CrudRequester(
                RequestSpecs.authAsUser(username, password),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest);
    }
}
