package iteration2.ui;

import api.generators.RandomData;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.requests.steps.DepositSteps;
import ui.pages.BankAlert;
import ui.pages.TransferPage;

import static org.assertj.core.api.Assertions.assertThat;

public class TransferTest extends BaseUiTest {

    @Test
    public void userCanMakeTransferWithValidAmountToAnotherAccountTest() {
        double deposit = 5000.0;

        double amount = RandomData.getValidTransferAmount(deposit);

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        authAsUser(sender);

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                        .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage()
                                + amount + " to account ACC" + accountBeforeTransferForReceiver.getId() + "!");

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance() - amount);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance() + amount);


    }

    @Test
    public void userCanRepeatTransferOperationFromHistoryTest() {
        double deposit = 5000.0;
        double amount = RandomData.getValidTransferAmount(deposit);

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        authAsUser(sender);

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage()
                        + amount + " to account ACC" + accountBeforeTransferForReceiver.getId() + "!");

        new TransferPage().open().moveToTransferAgainOption()
                .repeatTransfer(accountBeforeTransferForSender.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.REPEAT_TRANSFER_SUCCESSFUL.getMessage() + amount + " successful from Account " + accountBeforeTransferForSender.getId() + " to " + accountBeforeTransferForReceiver.getId() + "!");

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance() - amount * 2);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance() + amount * 2);

    }

    @Test
    public void userCanNotMakeTransferWithoutConfirmationTest() {
        double deposit = 5000.0;
        double amount = RandomData.getValidTransferAmount(deposit);

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        authAsUser(sender);

        new TransferPage().open().checkTransferOptions()
                .tryToMakeTransferWithoutConfirmation(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.FILL_ALL_FIELDS_AND_CONFIRM.getMessage());

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());

    }

    @Test
    public void userCanNotRepeatTransferOperationFromHistoryWithoutConfirmationTest() {
        double deposit = 5000.0;
        double amount = RandomData.getValidTransferAmount(deposit);

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        authAsUser(sender);

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage()
                        + amount + " to account ACC" + accountBeforeTransferForReceiver.getId() + "!");

        new TransferPage().open().moveToTransferAgainOption()
                .tryToRepeatTransferWithoutConfirmation(accountBeforeTransferForSender.getId(), amount);

    }

    @Test
    public void userCanNotMakeTransferMoreAvailableBalanceTest() {
        double deposit = 5000.0;
        double amount = 5000.01;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        authAsUser(sender);

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.INVALID_TRANSFER.getMessage());

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());

    }

    @Test
    public void userCanNotMakeTransferWithEmptyRequiredFieldTest() {
        double deposit = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        authAsUser(sender);

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId())
                .checkAlertMessageAndAccept(BankAlert.FILL_ALL_FIELDS_AND_CONFIRM.getMessage());

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());


    }

}
