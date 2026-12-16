package api.models.comparison;

import api.dao.AccountDao;
import api.models.AccountResponse;
import org.assertj.core.api.SoftAssertions;

import static org.assertj.core.api.AssertionsForClassTypes.within;

public class AccountAssertions {
    private AccountAssertions() {}

    public static void accountBalanceIncreasedBy(SoftAssertions softly, AccountResponse accountBefore, AccountResponse accountAfter, double amount) {

        softly.assertThat(accountAfter.getBalance())
                .isCloseTo(
                        accountBefore.getBalance() + amount,
                        within(0.001)
                );
    }

    public static void accountBalanceDecreasedBy(SoftAssertions softly, AccountResponse accountBefore, AccountResponse accountAfter, double amount) {

        softly.assertThat(accountAfter.getBalance())
                .isCloseTo(
                        accountBefore.getBalance() - amount,
                        within(0.001)
                );
    }

    public static void accountBalanceUnchanged(SoftAssertions softly, AccountResponse accountBefore, AccountResponse accountAfter) {

        softly.assertThat(accountAfter.getBalance())
                .isEqualTo(accountBefore.getBalance());
    }

    public static void accountBalanceIncreasedBy(SoftAssertions softly, AccountDao accountBefore, AccountDao accountAfter, double amount) {

        softly.assertThat(accountAfter.getBalance())
                .isCloseTo(
                        accountBefore.getBalance() + amount,
                        within(0.001)
                );
    }

    public static void accountBalanceDecreasedBy(SoftAssertions softly, AccountDao accountBefore, AccountDao accountAfter, double amount) {

        softly.assertThat(accountAfter.getBalance())
                .isCloseTo(
                        accountBefore.getBalance() - amount,
                        within(0.001)
                );
    }

    public static void accountBalanceUnchanged(SoftAssertions softly, AccountDao accountBefore, AccountDao accountAfter) {

        softly.assertThat(accountAfter.getBalance())
                .isEqualTo(accountBefore.getBalance());
    }
}
