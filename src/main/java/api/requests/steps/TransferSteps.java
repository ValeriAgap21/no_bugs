package api.requests.steps;

import api.models.CreateUserRequest;
import api.models.TransferRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

public class TransferSteps {
  public static void makeTransfer(
      CreateUserRequest userRequest,
      Integer senderAccountId,
      Integer receiverAccountId,
      double amount) {

    TransferRequest transferRequest =
        TransferRequest.builder()
            .senderAccountId(senderAccountId)
            .receiverAccountId(receiverAccountId)
            .amount(amount)
            .build();

    new CrudRequester(
            RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
            Endpoint.TRANSFER,
            ResponseSpecs.requestReturnsOK())
        .post(transferRequest);
  }

  public static void makeInvalidTransfer(
      CreateUserRequest userRequest,
      Integer senderAccountId,
      Integer receiverAccountId,
      double amount,
      String error) {
    TransferRequest transferRequest =
        TransferRequest.builder()
            .senderAccountId(senderAccountId)
            .receiverAccountId(receiverAccountId)
            .amount(amount)
            .build();

    new CrudRequester(
            RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
            Endpoint.TRANSFER,
            ResponseSpecs.requestReturnsBadRequest(error))
        .post(transferRequest);
  }
}
