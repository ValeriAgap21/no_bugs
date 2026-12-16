package iteration2.ui;

import api.generators.RandomData;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.DepositMoneyPage;


public class DepositTest extends BaseUiTest {
    @Test
    @UserSession(accounts = 1)
    public void userCanMakeDepositWithValidAmountTest() {
        double amount = RandomData.getValidDepositAmount();

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_DEPOSITED.getMessage(amount, SessionStorage.getAccount().getId()))
                .checkBalanceIncreasedByOnApiLevel(amount);
    }

    @Test
    @UserSession(accounts = 1)
    public void userCanNotMakeDepositWithMoreThanMaxSum() {

        double amount = RandomData.getDepositAmountAboveLimit();

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(amount)
                .checkAlertMessageAndAccept(BankAlert.DEPOSIT_MUST_BE_LESS_OR_EQUAL_5000.getMessage())
                .checkBalanceUnchangedOnApiLevel();
    }

    @Test
    @UserSession(accounts = 1)
    public void userCanNotMakeDepositWithEmptyAmountField() {

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDepositWithEmptyAmount()
                .checkAlertMessageAndAccept(BankAlert.ENTER_A_VALID_AMOUNT.getMessage())
                .checkBalanceUnchangedOnApiLevel();
    }
}
