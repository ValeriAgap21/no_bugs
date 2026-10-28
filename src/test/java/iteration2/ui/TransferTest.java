package iteration2.ui;

import api.generators.RandomData;
import api.models.AccountResponse;
import api.requests.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.TransferPage;

import static org.assertj.core.api.Assertions.assertThat;

public class TransferTest extends BaseUiTest {

    @Test
    @UserSession(value = 2, auth = 1)
    public void userCanMakeTransferWithValidAmountToAnotherAccountTest() {
        double deposit = RandomData.getValidDepositAmount();
        double amount = RandomData.getValidTransferAmount(deposit);

        UserSteps sender = SessionStorage.getSteps(1);
        UserSteps receiver = SessionStorage.getSteps(2);

        AccountResponse senderAccount = sender.createAccount();

        sender.makeDeposit(senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAccount = receiver.createAccount();

        AccountResponse accountBeforeTransferForReceiver = receiver.getAccount(receiverAccount.getId());

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                        .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage(amount, accountBeforeTransferForReceiver.getId()));

        AccountResponse accountAfterTransferForSender = sender.getAccount(accountBeforeTransferForSender.getId());

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance() - amount);

        AccountResponse accountAfterTransferForReceiver = receiver.getAccount(accountBeforeTransferForReceiver.getId());

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance() + amount);
    }

    @Test
    @UserSession(value = 2, auth = 1)
    public void userCanRepeatTransferOperationFromHistoryTest() {
        double deposit = RandomData.getValidDepositAmount();
        double amount = RandomData.getValidTransferAmount(deposit / 2);

        UserSteps sender = SessionStorage.getSteps(1);
        UserSteps receiver = SessionStorage.getSteps(2);

        AccountResponse senderAccount = sender.createAccount();

        sender.makeDeposit(senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAccount = receiver.createAccount();

        AccountResponse accountBeforeTransferForReceiver = receiver.getAccount(receiverAccount.getId());

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage(amount, accountBeforeTransferForReceiver.getId()));

        new TransferPage().open().moveToTransferAgainOption()
                .repeatTransfer(accountBeforeTransferForSender.getId(), amount)
                .checkAlertMessageAndAcceptSoftly(softly, BankAlert.REPEAT_TRANSFER_SUCCESSFUL.getMessage(amount,accountBeforeTransferForSender.getId(),accountBeforeTransferForReceiver.getId()));

        AccountResponse accountAfterTransferForSender = sender.getAccount(accountBeforeTransferForSender.getId());

        softly.assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance() - amount * 2);

        AccountResponse accountAfterTransferForReceiver = receiver.getAccount(accountBeforeTransferForReceiver.getId());

        softly.assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance() + amount * 2);
    }

    @Test
    @UserSession(value = 2, auth = 1)
    public void userCanNotMakeTransferWithoutConfirmationTest() {
        double deposit = RandomData.getValidDepositAmount();
        double amount = RandomData.getValidTransferAmount(deposit);

        UserSteps sender = SessionStorage.getSteps(1);
        UserSteps receiver = SessionStorage.getSteps(2);

        AccountResponse senderAccount = sender.createAccount();

        sender.makeDeposit(senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAccount = receiver.createAccount();

        AccountResponse accountBeforeTransferForReceiver = receiver.getAccount(receiverAccount.getId());

        new TransferPage().open().checkTransferOptions()
                .tryToMakeTransferWithoutConfirmation(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.FILL_ALL_FIELDS_AND_CONFIRM.getMessage());

        AccountResponse accountAfterTransferForSender = sender.getAccount(accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = receiver.getAccount(accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());
    }

    @Test
    @UserSession(value = 2, auth = 1)
    public void userCanNotRepeatTransferOperationFromHistoryWithoutConfirmationTest() {
        double deposit = RandomData.getValidDepositAmount();
        double amount = RandomData.getValidTransferAmount(deposit);

        UserSteps sender = SessionStorage.getSteps(1);
        UserSteps receiver = SessionStorage.getSteps(2);

        AccountResponse senderAccount = sender.createAccount();

        sender.makeDeposit(senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAccount = receiver.createAccount();

        AccountResponse accountBeforeTransferForReceiver = receiver.getAccount(receiverAccount.getId());

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage(amount, accountBeforeTransferForReceiver.getId()));

        new TransferPage().open().moveToTransferAgainOption()
                .tryToRepeatTransferWithoutConfirmation(accountBeforeTransferForSender.getId(), amount);
    }

    @Test
    @UserSession(value = 2, auth = 1)
    public void userCanNotMakeTransferMoreAvailableBalanceTest() {
        double deposit = RandomData.getValidDepositAmount();
        double amount = RandomData.getDepositAmountAboveLimit();

        UserSteps sender = SessionStorage.getSteps(1);
        UserSteps receiver = SessionStorage.getSteps(2);

        AccountResponse senderAccount = sender.createAccount();

        sender.makeDeposit(senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAccount = receiver.createAccount();

        AccountResponse accountBeforeTransferForReceiver = receiver.getAccount(receiverAccount.getId());

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.INVALID_TRANSFER.getMessage());

        AccountResponse accountAfterTransferForSender = sender.getAccount(accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = receiver.getAccount(accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());
    }

    @Test
    @UserSession(value = 2, auth = 1)
    public void userCanNotMakeTransferWithEmptyRequiredFieldTest() {
        double deposit = RandomData.getValidDepositAmount();

        UserSteps sender = SessionStorage.getSteps(1);
        UserSteps receiver = SessionStorage.getSteps(2);

        AccountResponse senderAccount = sender.createAccount();

        sender.makeDeposit(senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAccount = receiver.createAccount();

        AccountResponse accountBeforeTransferForReceiver = receiver.getAccount(receiverAccount.getId());

        new TransferPage().open().checkTransferOptions()
                .makeTransfer(accountBeforeTransferForSender.getId(), accountBeforeTransferForReceiver.getId())
                .checkAlertMessageAndAccept(BankAlert.FILL_ALL_FIELDS_AND_CONFIRM.getMessage());

        AccountResponse accountAfterTransferForSender = sender.getAccount(accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = receiver.getAccount(accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());
    }

}
