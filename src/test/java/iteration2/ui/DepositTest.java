package iteration2.ui;

import api.generators.RandomData;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import ui.pages.BankAlert;
import ui.pages.DepositMoneyPage;

import static org.assertj.core.api.Assertions.assertThat;

public class DepositTest extends BaseUiTest {
    @Test
    public void userCanMakeDepositWithValidAmountTest() {
        CreateUserRequest user = AdminSteps.createUser();

        authAsUser(user);

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(user);

        double amount = RandomData.getValidDepositAmount();

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(accountBeforeDeposit.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.SUCCESSFULLY_DEPOSITED.getMessage()
                        + amount + " to account ACC" + accountBeforeDeposit.getId() + "!");

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(user, accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance() + amount);
    }

    @Test
    public void userCanNotMakeDepositWithMoreThanMaxSum() {
        CreateUserRequest user = AdminSteps.createUser();

        authAsUser(user);

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(user);

        double amount = 5000.01;

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(accountBeforeDeposit.getId(), amount)
                .checkAlertMessageAndAccept(BankAlert.DEPOSIT_MUST_BE_LESS_OR_EQUAL_5000.getMessage());

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(user, accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());
    }

    @Test
    public void userCanNotMakeDepositWithEmptyAmountField() {
        CreateUserRequest user = AdminSteps.createUser();

        authAsUser(user);

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(user);

        new DepositMoneyPage()
                .open()
                .checkHeader()
                .makeDeposit(accountBeforeDeposit.getId())
                .checkAlertMessageAndAccept(BankAlert.ENTER_A_VALID_AMOUNT.getMessage());

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(user, accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());
    }
}
