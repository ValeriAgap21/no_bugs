package iteration2.ui;

import api.generators.RandomData;
import api.models.AccountResponse;
import api.requests.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.DepositMoneyPage;

import static org.assertj.core.api.Assertions.assertThat;

public class DepositTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanMakeDepositWithValidAmountTest() {
        UserSteps userSteps = SessionStorage.getSteps();

        AccountResponse accountBeforeDeposit = userSteps.createAccount();

        double amount = RandomData.getValidDepositAmount();

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(accountBeforeDeposit.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_DEPOSITED.getMessage(amount, accountBeforeDeposit.getId()));

        AccountResponse accountAfterDeposit = userSteps.getAccount(accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance() + amount);
    }

    @Test
    @UserSession
    public void userCanNotMakeDepositWithMoreThanMaxSum() {
        UserSteps userSteps = SessionStorage.getSteps();

        AccountResponse accountBeforeDeposit = userSteps.createAccount();

        double amount = RandomData.getDepositAmountAboveLimit();

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(accountBeforeDeposit.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.DEPOSIT_MUST_BE_LESS_OR_EQUAL_5000.getMessage());

        AccountResponse accountAfterDeposit = userSteps.getAccount(accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());
    }

    @Test
    @UserSession
    public void userCanNotMakeDepositWithEmptyAmountField() {
        UserSteps userSteps = SessionStorage.getSteps();

        AccountResponse accountBeforeDeposit = userSteps.createAccount();

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(accountBeforeDeposit.getId())
                .checkAlertMessageAndAccept(BankAlert.ENTER_A_VALID_AMOUNT.getMessage());

        AccountResponse accountAfterDeposit = userSteps.getAccount(accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());
    }
}
