package api.requests.steps;

import api.models.CreateUserRequest;
import api.models.DepositRequest;
import api.models.DepositWithFraudCheckRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

public class DepositSteps {

    public static void makeDeposit(CreateUserRequest userRequest, Integer id, Double balance) {

        DepositRequest depositRequest = DepositRequest.builder()
                .id(id)
                .balance(balance)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest);
    }

    public static void makeInvalidDeposit(CreateUserRequest userRequest, Integer id, Double balance, String error) {

        DepositRequest depositRequest = DepositRequest.builder()
                .id(id)
                .balance(balance)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsBadRequest(error))
                .post(depositRequest);
    }
}
