package ui.pages;

import api.requests.steps.AccountSteps;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import common.storage.SessionStorage;
import lombok.Getter;

import static com.codeborne.selenide.Selenide.$;

@Getter
public class DepositMoneyPage extends BasePage<DepositMoneyPage>{

    private SelenideElement depositMoneyHeader = $(Selectors.byText("\uD83D\uDCB0 Deposit Money"));
    private SelenideElement accountField = $(Selectors.byClassName("account-selector"));
    private SelenideElement amountField = $(Selectors.byAttribute("placeholder", "Enter amount"));
    private SelenideElement depositButton = $(Selectors.byText("\uD83D\uDCB5 Deposit"));

    @Override
    public String url() {
        return "/deposit";
    }

    public DepositMoneyPage makeDeposit(Integer accountId, double amount ) {
        accountField.selectOptionByValue(String.valueOf(accountId));
        amountField.setValue(String.valueOf(amount));
        depositButton.click();
        return this;
    }

    public DepositMoneyPage checkHeader() {
        depositMoneyHeader.shouldBe(Condition.visible);
        return this;
    }

    public DepositMoneyPage makeDeposit(Integer accountId) {
        accountField.selectOptionByValue(String.valueOf(accountId));
        depositButton.click();
        return this;
    }

    public DepositMoneyPage makeDeposit(double amount) {
        return makeDeposit(SessionStorage.getAccount().getId(), amount);
    }

    public DepositMoneyPage makeDepositWithEmptyAmount() {
        return makeDeposit(SessionStorage.getAccount().getId());
    }

    public DepositMoneyPage checkBalanceIncreasedByOnApiLevel(double amount) {

        AccountSteps.checkBalanceIncreasedBy(
                SessionStorage.getSteps(),
                SessionStorage.getAccount(),
                amount
        );

        return this;
    }

    public DepositMoneyPage checkBalanceUnchangedOnApiLevel() {

        AccountSteps.checkBalanceUnchanged(
                SessionStorage.getSteps(),
                SessionStorage.getAccount()
        );

        return this;
    }
}
