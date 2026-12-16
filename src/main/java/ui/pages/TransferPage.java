package ui.pages;

import api.requests.steps.AccountSteps;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import common.storage.SessionStorage;

import java.util.Locale;

import static com.codeborne.selenide.Selenide.$;

public class TransferPage extends BasePage<TransferPage>{

    private SelenideElement newTransferOption = $(Selectors.byText("\uD83C\uDD95 New Transfer"));
    private SelenideElement transferAgainOption = $(Selectors.byText("\uD83D\uDD01 Transfer Again"));
    private SelenideElement senderAccountField = $(Selectors.byClassName("account-selector"));
    private SelenideElement recipientAccountNumberField = $(Selectors.byAttribute("placeholder", "Enter recipient account number"));
    private SelenideElement amountField = $(Selectors.byAttribute("placeholder", "Enter amount"));
    private SelenideElement confirmationCheckbox = $(Selectors.byId("confirmCheck"));
    private SelenideElement sendTransfer = $(Selectors.byText("\uD83D\uDE80 Send Transfer"));
    private SelenideElement matchingTransaction = $(Selectors.byText("Matching Transactions"));
    private SelenideElement modalWindow = $(Selectors.byClassName("modal-content"));
    private SelenideElement repeatTransfer = $(Selectors.byText("\uD83D\uDD01 Repeat Transfer"));
    private SelenideElement accountForm = $(Selectors.byCssSelector("select.form-control"));

    @Override
    public String url() {
        return "/transfer";
    }

    public TransferPage checkTransferOptions() {
        newTransferOption.shouldBe(Condition.visible);
        transferAgainOption.shouldBe(Condition.visible);
        return this;
    }

    public TransferPage makeTransfer(Integer senderAccountId, Integer recipientAccountId, double amount) {
        senderAccountField.selectOptionByValue(String.valueOf(senderAccountId));
        recipientAccountNumberField.setValue("ACC"+recipientAccountId);
        amountField.setValue(String.valueOf(amount));
        confirmationCheckbox.click();
        sendTransfer.click();
        return this;
    }

    public TransferPage makeTransfer(Integer senderAccountId, Integer recipientAccountId) {
        senderAccountField.selectOptionByValue(String.valueOf(senderAccountId));
        recipientAccountNumberField.setValue("ACC"+recipientAccountId);
        confirmationCheckbox.click();
        sendTransfer.click();
        return this;
    }

    public TransferPage tryToMakeTransferWithoutConfirmation(Integer senderAccountId, Integer recipientAccountId, double amount) {
        senderAccountField.selectOptionByValue(String.valueOf(senderAccountId));
        recipientAccountNumberField.setValue("ACC"+recipientAccountId);
        amountField.setValue(String.valueOf(amount));
        confirmationCheckbox.shouldNotBe(Condition.checked);
        sendTransfer.click();
        return this;
    }

    public TransferPage moveToTransferAgainOption() {
        transferAgainOption.click();
        matchingTransaction.shouldBe(Condition.visible);
        return this;
    }

    public TransferPage repeatTransfer(Integer senderAccountId, double amount) {
        $(Selectors.byXpath(String.format(
                Locale.US,
                "//li[contains(., 'TRANSFER_OUT - $%.2f')]//button[contains(., 'Repeat')]",
                amount
        ))).click();
        modalWindow.shouldBe(Condition.visible);
        repeatTransfer.shouldBe(Condition.visible);
        accountForm.selectOptionByValue(String.valueOf(senderAccountId));
        Selenide.sleep(4000);
        confirmationCheckbox.click();
        sendTransfer.click();

        return this;
    }

    public TransferPage tryToRepeatTransferWithoutConfirmation(Integer senderAccountId, double amount) {
        $(Selectors.byXpath(String.format(
                Locale.US,
                "//li[contains(., 'TRANSFER_OUT - $%.2f')]//button[contains(., 'Repeat')]",
                amount
        ))).click();
        modalWindow.shouldBe(Condition.visible);
        repeatTransfer.shouldBe(Condition.visible);
        accountForm.selectOptionByValue(String.valueOf(senderAccountId));
        confirmationCheckbox.shouldNotBe(Condition.checked);
        sendTransfer.shouldBe(Condition.disabled);
        return this;
    }

    public TransferPage makeTransfer(double amount) {
        return makeTransfer(
                SessionStorage.getAccount(1).getId(),
                SessionStorage.getAccount(2).getId(),
                amount
        );
    }


    public TransferPage checkBalancesChangedOnApiLevel(double amount) {

        AccountSteps.checkBalanceDecreasedBy(
                SessionStorage.getSteps(1),
                SessionStorage.getAccount(1),
                amount
        );

        AccountSteps.checkBalanceIncreasedBy(
                SessionStorage.getSteps(2),
                SessionStorage.getAccount(2),
                amount
        );

        return this;
    }

    public TransferPage checkBalancesUnchangedOnApiLevel() {

        AccountSteps.checkBalanceUnchanged(
                SessionStorage.getSteps(1),
                SessionStorage.getAccount(1)
        );

        AccountSteps.checkBalanceUnchanged(
                SessionStorage.getSteps(2),
                SessionStorage.getAccount(2)
        );

        return this;
    }

    public TransferPage reloadTransferPage() {
        return open();
    }
}
