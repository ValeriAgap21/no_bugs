package iteration2;

import generators.RandomData;
import iteration1.api.BaseTest;
import models.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import requests.steps.AccountSteps;
import requests.steps.AdminSteps;
import requests.steps.DepositSteps;
import requests.steps.TransferSteps;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import java.util.stream.Stream;
import static models.comparison.AccountAssertions.*;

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

        double deposit = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);
        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.createAccount(receiver);

        TransferSteps.makeTransfer(sender, senderAccount.getId(), accountBeforeTransferForReceiver.getId(), amount);

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        accountBalanceDecreasedBy(softly, accountBeforeTransferForSender, accountAfterTransferForSender, amount);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        accountBalanceIncreasedBy(softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver, amount) ;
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
        double deposit = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);
        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);


        AccountResponse accountBeforeTransferForSender  = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.createAccount(receiver);

        TransferSteps.makeInvalidTransfer(sender, senderAccount.getId(), accountBeforeTransferForReceiver.getId(), amount, error);

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender .getId());

        accountBalanceUnchanged(softly, accountBeforeTransferForSender, accountAfterTransferForSender);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        accountBalanceUnchanged(softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver);

    }

    @Test
    public void userCanMakeTransferWithValidAmountToOtherOwnAccountTest() {

        double balance = RandomData.getValidDepositAmount();
        double amount = RandomData.getValidTransferAmount(balance);

        CreateUserRequest userRequest = AdminSteps.createUser();

        AccountResponse userAccount1  = AccountSteps.createAccount(userRequest);
        AccountResponse userAccount2  = AccountSteps.createAccount(userRequest);

        DepositSteps.makeDeposit(userRequest, userAccount1.getId(), balance);

        AccountResponse account1BeforeTransfer = AccountSteps.getAccounts(userRequest, userAccount1.getId());
        AccountResponse account2BeforeTransfer = AccountSteps.getAccounts(userRequest, userAccount2.getId());

        TransferSteps.makeTransfer(userRequest, userAccount1.getId(), userAccount2.getId(), amount);

        AccountResponse account1AfterTransfer = AccountSteps.getAccounts(userRequest, userAccount1.getId());
        AccountResponse account2AfterTransfer = AccountSteps.getAccounts(userRequest, userAccount2.getId());

        accountBalanceIncreasedBy(softly, account1BeforeTransfer, account1AfterTransfer, amount);

        accountBalanceIncreasedBy(softly, account2BeforeTransfer, account2AfterTransfer, amount);

    }

    @Test
    public void userCanNotMakeTransferFromOtherUserAccountTest() {

        double amount = RandomData.getValidTransferAmount();
        double balance = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        DepositSteps.makeDeposit(receiver, receiverAccount.getId(), balance);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        AccountResponse accountBeforeTransferForSender = AccountSteps.createAccount(sender);

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(accountBeforeTransferForReceiver.getId())
                .receiverAccountId(accountBeforeTransferForSender.getId())
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsForbidden("Unauthorized access to account"))
                .post(transferRequest);

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        accountBalanceUnchanged(softly, accountBeforeTransferForSender, accountAfterTransferForSender);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        accountBalanceUnchanged(softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver);

    }

    @Test
    public void userCanNotTransferMoreThanAvailableBalanceToOtherUsersAccountTest() {

       double amount = 3000.0;
       double balance = 1000.0;

       CreateUserRequest sender = AdminSteps.createUser();
       CreateUserRequest receiver = AdminSteps.createUser();

       AccountResponse senderAccount = AccountSteps.createAccount(sender);

       DepositSteps.makeDeposit(sender, senderAccount.getId(), balance);

       AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

       AccountResponse accountBeforeTransferForReceiver = AccountSteps.createAccount(receiver);

        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(accountBeforeTransferForSender.getId())
                .receiverAccountId(accountBeforeTransferForReceiver.getId())
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(sender.getUsername(), sender.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsBadRequest("Invalid transfer: insufficient funds or invalid accounts"))
                .post(transferRequest);

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        accountBalanceUnchanged(softly, accountBeforeTransferForSender, accountAfterTransferForSender);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        accountBalanceUnchanged(softly, accountBeforeTransferForReceiver, accountAfterTransferForReceiver);

    }


}
