package iteration2;

import generators.RandomData;
import iteration1.BaseTest;
import models.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.*;
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.within;

public class TransferTest extends BaseTest {

    public static Stream<Arguments> amountForTransferValidData() {
        return Stream.of(
                // amount field validation
                Arguments.of( 0.01),
                Arguments.of( 9999.99),
                Arguments.of( 10000));
    }

    @MethodSource("amountForTransferValidData")
    @ParameterizedTest
    public void userCanMakeTransferWithValidAmountToAnotherAccountTest(double amount) {
        CreateUserRequest sender = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(sender);

        CreateUserRequest receiver = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(receiver);

        AccountResponse senderAccount  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest firstDeposit = DepositRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(firstDeposit);

        DepositRequest secondDeposit = DepositRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(secondDeposit);

        List<AccountResponse> senderAccountsBeforeTransfer = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountBeforeTransferForSender =
                senderAccountsBeforeTransfer.stream()
                        .filter(account ->
                                account.getId().equals(senderAccount.getId()))
                        .findFirst()
                        .orElseThrow();

        AccountResponse accountBeforeTransferForReceiver  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(accountBeforeTransferForSender.getId())
                .receiverAccountId(accountBeforeTransferForReceiver.getId())
                .amount(amount)
                .build();

        new TransferRequester(RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);

        List<AccountResponse> accountsForSender = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForSender = accountsForSender.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForSender.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isCloseTo(
                        accountBeforeTransferForSender.getBalance() - amount,
                        within(0.001)
                );

        List<AccountResponse> accountsForReceiver = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForReceiver = accountsForReceiver.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForReceiver.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isCloseTo(
                        accountBeforeTransferForReceiver.getBalance() + amount,
                        within(0.001));
    }


    public static Stream<Arguments> amountForTransferInvalidData() {
        return Stream.of(
                // amount field validation
                Arguments.of( 0, "Transfer amount must be at least 0.01"),
                Arguments.of( -1, "Transfer amount must be at least 0.01"),
                Arguments.of( 10000.01, "Transfer amount cannot exceed 10000"));
    }

    @MethodSource("amountForTransferInvalidData")
    @ParameterizedTest
    public void userCanNotMakeTransferWithInvalidAmountToAnotherAccountTest(double amount, String error) {
        CreateUserRequest sender = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(sender);

        CreateUserRequest receiver = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(receiver);

        AccountResponse senderAccount  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest firstDeposit = DepositRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(firstDeposit);

        DepositRequest secondDeposit = DepositRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(secondDeposit);

        List<AccountResponse> senderAccountsBeforeTransfer = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountBeforeTransferForSender =
                senderAccountsBeforeTransfer.stream()
                        .filter(account ->
                                account.getId().equals(senderAccount.getId()))
                        .findFirst()
                        .orElseThrow();

        AccountResponse accountBeforeTransferForReceiver  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(accountBeforeTransferForSender.getId())
                .receiverAccountId(accountBeforeTransferForReceiver.getId())
                .amount(amount)
                .build();

        new TransferRequester(RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
                ResponseSpecs.requestReturnsBadRequest(error))
                .post(transferRequest);

        List<AccountResponse> accountsForSender = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForSender = accountsForSender.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForSender.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(
                        accountBeforeTransferForSender.getBalance());

        List<AccountResponse> accountsForReceiver = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForReceiver = accountsForReceiver.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForReceiver.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());

    }

    @Test
    public void userCanMakeTransferWithValidAmountToOtherOwnAccountTest() {

        double amount = RandomData.getValidTransferAmount();

        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        AccountResponse userAccount1  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        AccountResponse userAccount2  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest firstDeposit = DepositRequest.builder()
                .id(userAccount1.getId())
                .balance(5000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(firstDeposit);

        List<AccountResponse> userAccountsBeforeTransfer = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse account1BeforeTransfer  =
                userAccountsBeforeTransfer.stream()
                        .filter(account ->
                                account.getId().equals(userAccount1.getId()))
                        .findFirst()
                        .orElseThrow();

        AccountResponse account2BeforeTransfer =
                userAccountsBeforeTransfer.stream()
                        .filter(account ->
                                account.getId().equals(userAccount2.getId()))
                        .findFirst()
                        .orElseThrow();

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(account1BeforeTransfer .getId())
                .receiverAccountId(userAccount2.getId())
                .amount(amount)
                .build();

        new TransferRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);

        List<AccountResponse> userAccountsAfterTransfer = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse account1AfterTransfer =
                userAccountsAfterTransfer.stream()
                        .filter(account ->
                                account.getId().equals(userAccount1.getId()))
                        .findFirst()
                        .orElseThrow();

        AccountResponse account2AfterTransfer =
                userAccountsAfterTransfer.stream()
                        .filter(account ->
                                account.getId().equals(userAccount2.getId()))
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(account1AfterTransfer.getBalance())
                .isCloseTo(
                        account1BeforeTransfer.getBalance() - amount,
                        within(0.001)
                );

        softly.assertThat(account2AfterTransfer.getBalance())
                .isCloseTo(
                        account2BeforeTransfer.getBalance() + amount,
                        within(0.001)
                );

    }

    @Test
    public void userCanNotMakeTransferFromOtherUserAccountTest() {

        double amount = RandomData.getValidTransferAmount();

        CreateUserRequest sender = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(sender);

        CreateUserRequest receiver = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(receiver);

        AccountResponse receiverAccount  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest firstDeposit = DepositRequest.builder()
                .id(receiverAccount.getId())
                .balance(5000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(firstDeposit);

        List<AccountResponse> receiverAccountsBeforeTransfer = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountBeforeTransferForReceiver =
                receiverAccountsBeforeTransfer.stream()
                        .filter(account ->
                                account.getId().equals(receiverAccount.getId()))
                        .findFirst()
                        .orElseThrow();

        AccountResponse accountBeforeTransferForSender  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(accountBeforeTransferForReceiver.getId())
                .receiverAccountId(accountBeforeTransferForSender.getId())
                .amount(amount)
                .build();

        new TransferRequester(RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
                ResponseSpecs.requestReturnsForbidden("Unauthorized access to account"))
                .post(transferRequest);

        List<AccountResponse> accountsForSender = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForSender = accountsForSender.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForSender.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(
                        accountBeforeTransferForSender.getBalance());

        List<AccountResponse> accountsForReceiver = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForReceiver = accountsForReceiver.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForReceiver.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());

    }

    @Test
    public void userCanNotTransferMoreThanAvailableBalanceToOtherUsersAccountTest() {

       double amount = 3000.0;

        CreateUserRequest sender = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(sender);

        CreateUserRequest receiver = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(receiver);

        AccountResponse senderAccount  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        DepositRequest depositRequest  = DepositRequest.builder()
                .id(senderAccount.getId())
                .balance(1000.0)
                .build();

        new DepositRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest );

        List<AccountResponse> senderAccountsBeforeTransfer = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountBeforeTransferForSender =
                senderAccountsBeforeTransfer.stream()
                        .filter(account ->
                                account.getId().equals(senderAccount.getId()))
                        .findFirst()
                        .orElseThrow();

        AccountResponse accountBeforeTransferForReceiver  = new CreateAccountRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.entityWasCreated())
                .post()
                .extract()
                .as(AccountResponse.class);

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(accountBeforeTransferForSender.getId())
                .receiverAccountId(accountBeforeTransferForReceiver.getId())
                .amount(amount)
                .build();

        new TransferRequester(RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
                ResponseSpecs.requestReturnsBadRequest("Invalid transfer: insufficient funds or invalid accounts"))
                .post(transferRequest);

        List<AccountResponse> accountsForSender = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        sender.getUsername(),
                        sender.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForSender = accountsForSender.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForSender.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(
                        accountBeforeTransferForSender.getBalance());

        List<AccountResponse> accountsForReceiver = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        receiver.getUsername(),
                        receiver.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .jsonPath()
                .getList("", AccountResponse.class);

        AccountResponse accountAfterTransferForReceiver = accountsForReceiver.stream()
                .filter(account ->
                        account.getId().equals(accountBeforeTransferForReceiver.getId()))
                .findFirst()
                .orElseThrow();

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());
    }


}
