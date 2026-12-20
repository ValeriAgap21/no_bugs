package iteration2.api;

import static api.models.comparison.AccountAssertions.accountBalanceDecreasedBy;
import static api.models.comparison.AccountAssertions.accountBalanceIncreasedBy;
import static api.models.comparison.AccountAssertions.accountBalanceUnchanged;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomData;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.TransferRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.requests.steps.DepositSteps;
import api.requests.steps.TransferSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import common.annotations.APIVersion;
import iteration1.api.BaseTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class TransferTest extends BaseTest {

  public static Stream<Arguments> amountForTransferValidData() {
    return Stream.of(
        // amount field validation
        Arguments.of(0.01), Arguments.of(9999.99), Arguments.of(10000));
  }

  @MethodSource("amountForTransferValidData")
  @ParameterizedTest
  public void userCanMakeTransferWithValidAmountToAnotherAccountTest(double amount) {

    double deposit = 5000.0;

    CreateUserRequest sender = AdminSteps.createUser();
    final CreateUserRequest receiver = AdminSteps.createUser();

    AccountResponse senderAccount = AccountSteps.createAccount(sender);

    DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);
    DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

    // Get sender account before transfer
    AccountResponse accountBeforeTransferForSender =
        AccountSteps.getAccounts(sender, senderAccount.getId());

    AccountDao accountDaoBeforeTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForSender, accountDaoBeforeTransferForSender)
        .match();

    // Get receiver account before transfer
    AccountResponse accountBeforeTransferForReceiver = AccountSteps.createAccount(receiver);

    AccountDao accountDaoBeforeTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForReceiver, accountDaoBeforeTransferForReceiver)
        .match();

    // Make transfer
    TransferSteps.makeTransfer(
        sender, senderAccount.getId(), accountBeforeTransferForReceiver.getId(), amount);

    // Check sender balance in API
    AccountResponse accountAfterTransferForSender =
        AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

    accountBalanceDecreasedBy(
        softly, accountBeforeTransferForSender, accountAfterTransferForSender, amount);

    // Check receiver balance in API
    AccountResponse accountAfterTransferForReceiver =
        AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

    accountBalanceIncreasedBy(
        softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver, amount);

    // Check sender balance in DB
    AccountDao accountDaoAfterTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    accountBalanceDecreasedBy(
        softly, accountDaoBeforeTransferForSender, accountDaoAfterTransferForSender, amount);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForSender, accountDaoAfterTransferForSender)
        .match();

    // Check receiver balance in DB
    AccountDao accountDaoAfterTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    accountBalanceIncreasedBy(
        softly, accountDaoBeforeTransferForReceiver, accountDaoAfterTransferForReceiver, amount);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForReceiver, accountDaoAfterTransferForReceiver)
        .match();
  }

  public static Stream<Arguments> amountForTransferInvalidData() {
    return Stream.of(
        // amount field validation
        Arguments.of(0, "Transfer amount must be at least 0.01"),
        Arguments.of(-1, "Transfer amount must be at least 0.01"),
        Arguments.of(10000.01, "Transfer amount cannot exceed 10000"));
  }

  public static Stream<Arguments> amountForTransferInvalidDataDBVersion() {
    return Stream.of(
        // amount field validation
        Arguments.of(0, "Invalid transfer: insufficient funds or invalid accounts"),
        Arguments.of(-1, "Invalid transfer: insufficient funds or invalid accounts"),
        Arguments.of(10000.01, "Transfer amount cannot exceed 10000"));
  }

  @APIVersion("with_database_with_fix")
  @MethodSource("amountForTransferInvalidDataDBVersion")
  @ParameterizedTest
  public void userCanNotMakeTransferWithInvalidAmountToAnotherAccountTest(
      double amount, String error) {
    double deposit = 5000.0;

    CreateUserRequest sender = AdminSteps.createUser();
    final CreateUserRequest receiver = AdminSteps.createUser();

    AccountResponse senderAccount = AccountSteps.createAccount(sender);

    DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);
    DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

    // Get sender account before transfer
    AccountResponse accountBeforeTransferForSender =
        AccountSteps.getAccounts(sender, senderAccount.getId());

    AccountDao accountDaoBeforeTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForSender, accountDaoBeforeTransferForSender)
        .match();

    // Get receiver account before transfer
    AccountResponse accountBeforeTransferForReceiver = AccountSteps.createAccount(receiver);

    AccountDao accountDaoBeforeTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForReceiver, accountDaoBeforeTransferForReceiver)
        .match();

    // Make invalid transfer
    TransferSteps.makeInvalidTransfer(
        sender, senderAccount.getId(), accountBeforeTransferForReceiver.getId(), amount, error);

    // Check sender balance in API
    AccountResponse accountAfterTransferForSender =
        AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

    accountBalanceUnchanged(softly, accountBeforeTransferForSender, accountAfterTransferForSender);

    // Check receiver balance in API
    AccountResponse accountAfterTransferForReceiver =
        AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

    accountBalanceUnchanged(
        softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver);

    // Check sender balance in DB
    AccountDao accountDaoAfterTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    accountBalanceUnchanged(
        softly, accountDaoBeforeTransferForSender, accountDaoAfterTransferForSender);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForSender, accountDaoAfterTransferForSender)
        .match();

    // Check receiver balance in DB
    AccountDao accountDaoAfterTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    accountBalanceUnchanged(
        softly, accountDaoBeforeTransferForReceiver, accountDaoAfterTransferForReceiver);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForReceiver, accountDaoAfterTransferForReceiver)
        .match();
  }

  @Test
  public void userCanMakeTransferWithValidAmountToOtherOwnAccountTest() {

    double balance = RandomData.getValidDepositAmount();
    final double amount = RandomData.getValidTransferAmount(balance);

    CreateUserRequest userRequest = AdminSteps.createUser();

    AccountResponse userAccount1 = AccountSteps.createAccount(userRequest);
    AccountResponse userAccount2 = AccountSteps.createAccount(userRequest);

    DepositSteps.makeDeposit(userRequest, userAccount1.getId(), balance);

    // Get accounts before transfer
    AccountResponse account1BeforeTransfer =
        AccountSteps.getAccounts(userRequest, userAccount1.getId());
    AccountResponse account2BeforeTransfer =
        AccountSteps.getAccounts(userRequest, userAccount2.getId());

    AccountDao account1DaoBeforeTransfer =
        DataBaseSteps.getAccountByAccountNumber(account1BeforeTransfer.getAccountNumber());
    DaoAndModelAssertions.assertThat(account1BeforeTransfer, account1DaoBeforeTransfer).match();

    AccountDao account2DaoBeforeTransfer =
        DataBaseSteps.getAccountByAccountNumber(account2BeforeTransfer.getAccountNumber());
    DaoAndModelAssertions.assertThat(account2BeforeTransfer, account2DaoBeforeTransfer).match();

    // Make transfer
    TransferSteps.makeTransfer(userRequest, userAccount1.getId(), userAccount2.getId(), amount);

    // Get accounts after transfer
    AccountResponse account1AfterTransfer =
        AccountSteps.getAccounts(userRequest, userAccount1.getId());
    AccountResponse account2AfterTransfer =
        AccountSteps.getAccounts(userRequest, userAccount2.getId());

    // API checks
    accountBalanceDecreasedBy(softly, account1BeforeTransfer, account1AfterTransfer, amount);

    accountBalanceIncreasedBy(softly, account2BeforeTransfer, account2AfterTransfer, amount);

    // DB checks
    AccountDao account1DaoAfterTransfer =
        DataBaseSteps.getAccountByAccountNumber(account1DaoBeforeTransfer.getAccountNumber());

    accountBalanceDecreasedBy(softly, account1DaoBeforeTransfer, account1DaoAfterTransfer, amount);

    DaoAndModelAssertions.assertThat(account1AfterTransfer, account1DaoAfterTransfer).match();

    AccountDao account2DaoAfterTransfer =
        DataBaseSteps.getAccountByAccountNumber(account2DaoBeforeTransfer.getAccountNumber());

    accountBalanceIncreasedBy(softly, account2DaoBeforeTransfer, account2DaoAfterTransfer, amount);

    DaoAndModelAssertions.assertThat(account2AfterTransfer, account2DaoAfterTransfer).match();
  }

  @Test
  public void userCanNotMakeTransferFromOtherUserAccountTest() {

    double amount = RandomData.getValidTransferAmount();
    double balance = 5000.0;

    CreateUserRequest sender = AdminSteps.createUser();
    CreateUserRequest receiver = AdminSteps.createUser();

    AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

    DepositSteps.makeDeposit(receiver, receiverAccount.getId(), balance);

    AccountResponse accountBeforeTransferForReceiver =
        AccountSteps.getAccounts(receiver, receiverAccount.getId());

    AccountDao accountDaoBeforeTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForReceiver, accountDaoBeforeTransferForReceiver)
        .match();

    AccountResponse accountBeforeTransferForSender = AccountSteps.createAccount(sender);

    AccountDao accountDaoBeforeTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    TransferRequest transferRequest =
        TransferRequest.builder()
            .senderAccountId(accountBeforeTransferForReceiver.getId())
            .receiverAccountId(accountBeforeTransferForSender.getId())
            .amount(amount)
            .build();

    new CrudRequester(
            RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
            Endpoint.TRANSFER,
            ResponseSpecs.requestReturnsForbidden("Unauthorized access to account"))
        .post(transferRequest);

    AccountResponse accountAfterTransferForSender =
        AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

    accountBalanceUnchanged(softly, accountBeforeTransferForSender, accountAfterTransferForSender);

    AccountDao accountDaoAfterTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    accountBalanceUnchanged(
        softly, accountDaoBeforeTransferForSender, accountDaoAfterTransferForSender);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForSender, accountDaoAfterTransferForSender)
        .match();

    AccountResponse accountAfterTransferForReceiver =
        AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

    accountBalanceUnchanged(
        softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver);

    AccountDao accountDaoAfterTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    accountBalanceUnchanged(
        softly, accountDaoBeforeTransferForReceiver, accountDaoAfterTransferForReceiver);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForReceiver, accountDaoAfterTransferForReceiver)
        .match();
  }

  @Test
  public void userCanNotTransferMoreThanAvailableBalanceToOtherUsersAccountTest() {

    final double amount = 3000.0;
    double balance = 1000.0;

    CreateUserRequest sender = AdminSteps.createUser();
    CreateUserRequest receiver = AdminSteps.createUser();

    AccountResponse senderAccount = AccountSteps.createAccount(sender);

    DepositSteps.makeDeposit(sender, senderAccount.getId(), balance);

    AccountResponse accountBeforeTransferForSender =
        AccountSteps.getAccounts(sender, senderAccount.getId());

    AccountDao accountDaoBeforeTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForSender, accountDaoBeforeTransferForSender)
        .match();

    AccountResponse accountBeforeTransferForReceiver = AccountSteps.createAccount(receiver);

    AccountDao accountDaoBeforeTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    DaoAndModelAssertions.assertThat(
            accountBeforeTransferForReceiver, accountDaoBeforeTransferForReceiver)
        .match();

    TransferRequest transferRequest =
        TransferRequest.builder()
            .senderAccountId(accountBeforeTransferForSender.getId())
            .receiverAccountId(accountBeforeTransferForReceiver.getId())
            .amount(amount)
            .build();

    new CrudRequester(
            RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
            Endpoint.TRANSFER,
            ResponseSpecs.requestReturnsBadRequest(
                "Invalid transfer: insufficient funds or invalid accounts"))
        .post(transferRequest);

    AccountResponse accountAfterTransferForSender =
        AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

    accountBalanceUnchanged(softly, accountBeforeTransferForSender, accountAfterTransferForSender);

    AccountResponse accountAfterTransferForReceiver =
        AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

    accountBalanceUnchanged(
        softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver);

    AccountDao accountDaoAfterTransferForSender =
        DataBaseSteps.getAccountByAccountNumber(accountBeforeTransferForSender.getAccountNumber());

    accountBalanceUnchanged(
        softly, accountDaoBeforeTransferForSender, accountDaoAfterTransferForSender);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForSender, accountDaoAfterTransferForSender)
        .match();

    AccountDao accountDaoAfterTransferForReceiver =
        DataBaseSteps.getAccountByAccountNumber(
            accountBeforeTransferForReceiver.getAccountNumber());

    accountBalanceUnchanged(
        softly, accountDaoBeforeTransferForReceiver, accountDaoAfterTransferForReceiver);

    DaoAndModelAssertions.assertThat(
            accountAfterTransferForReceiver, accountDaoAfterTransferForReceiver)
        .match();
  }
}
