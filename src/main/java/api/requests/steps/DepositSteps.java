package api.requests.steps;

import api.models.CreateUserRequest;
import api.models.DepositRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

public class DepositSteps {

  public static void makeDeposit(CreateUserRequest userRequest, Integer accountId, Double amount) {

    DepositRequest depositRequest = DepositRequest.builder().accountId(accountId).amount(amount).build();

    new CrudRequester(
            RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
            Endpoint.DEPOSIT,
            ResponseSpecs.requestReturnsOK())
        .post(depositRequest);
  }

  public static void makeInvalidDeposit(
      CreateUserRequest userRequest, Integer accountId, Double amount, String error) {

    DepositRequest depositRequest = DepositRequest.builder().accountId(accountId).amount(amount).build();

    new CrudRequester(
            RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
            Endpoint.DEPOSIT,
            ResponseSpecs.requestReturnsBadRequest(error))
        .post(depositRequest);
  }
}
