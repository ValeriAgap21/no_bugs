package requests.steps;

import models.CreateUserRequest;
import models.DepositRequest;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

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
