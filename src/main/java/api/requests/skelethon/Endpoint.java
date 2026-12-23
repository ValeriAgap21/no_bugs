package api.requests.skelethon;

import api.models.AccountResponse;
import api.models.BaseModel;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.models.DepositRequest;
import api.models.LoginUserRequest;
import api.models.LoginUserResponse;
import api.models.ProfileResponse;
import api.models.TransactionResponse;
import api.models.TransferRequest;
import api.models.TransferResponse;
import api.models.UpdateProfileRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Endpoint {
  ADMIN_USER("/admin/users", CreateUserRequest.class, CreateUserResponse.class),

  LOGIN("/auth/login", LoginUserRequest.class, LoginUserResponse.class),

  ACCOUNTS("/accounts", BaseModel.class, AccountResponse.class),

  DEPOSIT("/accounts/deposit", DepositRequest.class, AccountResponse.class),

  CUSTOMER_ACCOUNTS("/customer/accounts", BaseModel.class, AccountResponse.class),

  TRANSFER("/accounts/transfer", TransferRequest.class, TransactionResponse.class),

  CUSTOMER_PROFILE("/customer/profile", BaseModel.class, ProfileResponse.class),

  UPDATE_PROFILE("/customer/profile", UpdateProfileRequest.class, ProfileResponse.class),
  TRANSFER_WITH_FRAUD_CHECK(
      "/accounts/transfer-with-fraud-check", TransferRequest.class, TransferResponse.class);

  private final String url;
  private final Class<? extends BaseModel> requestModel;
  private final Class<? extends BaseModel> responseModel;
}
