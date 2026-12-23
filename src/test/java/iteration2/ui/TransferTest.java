package iteration2.ui;

import api.generators.RandomData;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.TransferPage;

public class TransferTest extends BaseUiTest {

  @Test
  @UserSession(value = 2, auth = 1, accounts = 1, deposit = true)
  public void userCanMakeTransferWithValidAmountToAnotherAccountTest() {
    double amount = RandomData.getValidTransferAmount(
            SessionStorage.getAccount(1).getBalance());

    new TransferPage()
            .open()
            .checkTransferOptions()
            .makeTransfer(amount)
            .checkAlertMessageAndAccept(
                    BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage(
                            amount, SessionStorage.getAccount(2).getAccountNumber()))
            .checkBalancesChangedOnApiLevel(amount);
  }

  @Test
  @UserSession(value = 2, auth = 1, accounts = 1, deposit = true)
  public void userCanRepeatTransferOperationFromHistoryTest() {
    double amount = RandomData.getValidTransferAmount(
            SessionStorage.getAccount(1).getBalance() / 2);

    SoftAssertions softly = new SoftAssertions();

    new TransferPage()
            .open()
            .checkTransferOptions()
            .makeTransfer(
                    SessionStorage.getAccount(1).getId(),
                    SessionStorage.getAccount(2).getAccountNumber(),
                    amount)
            .checkAlertMessageAndAccept(
                    BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage(
                            amount, SessionStorage.getAccount(2).getAccountNumber()))
            .reloadTransferPage()
            .moveToTransferAgainOption()
            .selectAccountForTransactionHistory(SessionStorage.getAccount(1).getId())
            .repeatTransfer(SessionStorage.getAccount(1).getId(), amount)
            .checkAlertMessageAndAcceptSoftly(
                    softly,
                    BankAlert.REPEAT_TRANSFER_SUCCESSFUL.getMessage(
                            amount,
                            SessionStorage.getAccount(1).getId(),
                            SessionStorage.getAccount(2).getId()))
            .checkBalancesChangedOnApiLevel(amount * 2);

    softly.assertAll();
  }

  @Test
  @UserSession(value = 2, auth = 1, accounts = 1, deposit = true)
  public void userCanNotMakeTransferWithoutConfirmationTest() {
    double amount = RandomData.getValidTransferAmount(
            SessionStorage.getAccount(1).getBalance());

    new TransferPage()
            .open()
            .checkTransferOptions()
            .tryToMakeTransferWithoutConfirmation(
                    SessionStorage.getAccount(1).getId(),
                    SessionStorage.getAccount(2).getAccountNumber(),
                    amount)
            .checkAlertMessageAndAccept(
                    BankAlert.FILL_ALL_FIELDS_AND_CONFIRM.getMessage())
            .checkBalancesUnchangedOnApiLevel();
  }

  @Test
  @UserSession(value = 2, auth = 1, accounts = 1, deposit = true)
  public void userCanNotRepeatTransferOperationFromHistoryWithoutConfirmationTest() {
    double amount = RandomData.getValidTransferAmount(
            SessionStorage.getAccount(1).getBalance() / 2);

    new TransferPage()
            .open()
            .checkTransferOptions()
            .makeTransfer(
                    SessionStorage.getAccount(1).getId(),
                    SessionStorage.getAccount(2).getAccountNumber(),
                    amount)
            .checkAlertMessageAndAccept(
                    BankAlert.SUCCESSFULLY_TRANSFERRED.getMessage(
                            amount, SessionStorage.getAccount(2).getAccountNumber()))
            .reloadTransferPage()
            .moveToTransferAgainOption()
            .selectAccountForTransactionHistory(SessionStorage.getAccount(1).getId())
            .tryToRepeatTransferWithoutConfirmation(
                    SessionStorage.getAccount(1).getId(), amount)
            .checkBalancesChangedOnApiLevel(amount);
  }

  @Test
  @UserSession(value = 2, auth = 1, accounts = 1, deposit = true)
  public void userCanNotMakeTransferMoreAvailableBalanceTest() {
    double amount = RandomData.getDepositAmountAboveLimit();

    new TransferPage()
            .open()
            .checkTransferOptions()
            .makeTransfer(
                    SessionStorage.getAccount(1).getId(),
                    SessionStorage.getAccount(2).getAccountNumber(),
                    amount)
            .checkAlertMessageAndAccept(
                    BankAlert.INVALID_TRANSFER.getMessage())
            .checkBalancesUnchangedOnApiLevel();
  }

  @Test
  @UserSession(value = 2, auth = 1, accounts = 1, deposit = true)
  public void userCanNotMakeTransferWithEmptyRequiredFieldTest() {
    new TransferPage()
            .open()
            .checkTransferOptions()
            .makeTransfer(
                    SessionStorage.getAccount(1).getId(),
                    SessionStorage.getAccount(2).getAccountNumber())
            .checkAlertMessageAndAccept(
                    BankAlert.FILL_ALL_FIELDS_AND_CONFIRM.getMessage())
            .checkBalancesUnchangedOnApiLevel();
  }
}
