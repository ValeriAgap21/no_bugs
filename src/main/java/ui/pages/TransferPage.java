package ui.pages;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

import api.requests.steps.AccountSteps;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import common.storage.SessionStorage;

import java.util.Locale;

public class TransferPage extends BasePage<TransferPage> {

  private SelenideElement newTransferOption = $(Selectors.byText("🆕 New Transfer"));
  private SelenideElement transferAgainOption = $(Selectors.byText("🔁 Transfer Again"));
  private SelenideElement senderAccountField = $(Selectors.byClassName("account-selector"));
  private SelenideElement recipientAccountNumberField =
      $(Selectors.byAttribute("placeholder", "Enter recipient account number"));
  private SelenideElement amountField = $(Selectors.byAttribute("placeholder", "Enter amount"));
  private SelenideElement confirmationCheckbox = $(Selectors.byId("confirmCheck"));
  private SelenideElement sendTransfer = $(Selectors.byText("🚀 Send Transfer"));
  private SelenideElement modalWindow = $(Selectors.byClassName("modal-content"));
  private SelenideElement repeatTransfer = $(Selectors.byText("🔁 Repeat Transfer"));
  private SelenideElement accountForm = $(Selectors.byCssSelector("select.form-control"));
  private SelenideElement transactionHistory = $(Selectors.byText("Transaction History"));

  @Override
  public String url() {
    return "/transfer";
  }

  public TransferPage checkTransferOptions() {
    newTransferOption.shouldBe(visible);
    transferAgainOption.shouldBe(visible);
    return this;
  }

  public TransferPage makeTransfer(
      Integer senderAccountId, String recipientAccountNumber, double amount) {
    senderAccountField.selectOptionByValue(String.valueOf(senderAccountId));
    recipientAccountNumberField.setValue(recipientAccountNumber);
    amountField.setValue(String.valueOf(amount));
    confirmationCheckbox.click();
    Selenide.sleep(4000);
    sendTransfer.click();
    return this;
  }

  public TransferPage makeTransfer(Integer senderAccountId, String recipientAccountNumber) {
    senderAccountField.selectOptionByValue(String.valueOf(senderAccountId));
    recipientAccountNumberField.setValue(recipientAccountNumber);
    confirmationCheckbox.click();
    Selenide.sleep(4000);
    sendTransfer.click();
    return this;
  }

  public TransferPage makeTransfer(double amount) {
    return makeTransfer(
            SessionStorage.getAccount(1).getId(), SessionStorage.getAccount(2).getAccountNumber(), amount);
  }

  public TransferPage tryToMakeTransferWithoutConfirmation(Integer senderAccountId, String recipientAccountNumber, double amount) {
    senderAccountField.selectOptionByValue(String.valueOf(senderAccountId));
    recipientAccountNumberField.setValue(recipientAccountNumber);
    amountField.setValue(String.valueOf(amount));
    confirmationCheckbox.shouldNotBe(Condition.checked);
    sendTransfer.click();
    return this;
  }

  public TransferPage moveToTransferAgainOption() {
    transferAgainOption.click();
    transactionHistory.shouldBe(visible);
    return this;
  }

  public TransferPage repeatTransfer(Integer senderAccountId, double amount) {
    $(Selectors.byXpath(
            String.format(
                Locale.US,
                    "//li[.//strong[text()='TRANSFER_OUT'] and contains(., '$%.2f')]//button[contains(., 'Repeat')]",
                amount)))
            .click();
    modalWindow.shouldBe(visible);
    repeatTransfer.shouldBe(visible);
    accountForm.selectOptionByValue(String.valueOf(senderAccountId));
    Selenide.sleep(4000);
    confirmationCheckbox.click();
    sendTransfer.click();

    return this;
  }

  public TransferPage tryToRepeatTransferWithoutConfirmation(
      Integer senderAccountId, double amount) {
    $(Selectors.byXpath(
            String.format(
                Locale.US,
                    "//li[.//strong[text()='TRANSFER_OUT'] and contains(., '$%.2f')]//button[contains(., 'Repeat')]",
                amount)))
            .click();
    modalWindow.shouldBe(visible);
    repeatTransfer.shouldBe(visible);
    accountForm.selectOptionByValue(String.valueOf(senderAccountId));
    confirmationCheckbox.shouldNotBe(Condition.checked);
    sendTransfer.shouldBe(Condition.disabled);
    return this;
  }

  public TransferPage checkBalancesChangedOnApiLevel(double amount) {

    AccountSteps.checkBalanceDecreasedBy(
        SessionStorage.getSteps(1), SessionStorage.getAccount(1), amount);

    AccountSteps.checkBalanceIncreasedBy(
        SessionStorage.getSteps(2), SessionStorage.getAccount(2), amount);

    return this;
  }

  public TransferPage checkBalancesUnchangedOnApiLevel() {

    AccountSteps.checkBalanceUnchanged(SessionStorage.getSteps(1), SessionStorage.getAccount(1));

    AccountSteps.checkBalanceUnchanged(SessionStorage.getSteps(2), SessionStorage.getAccount(2));

    return this;
  }

  public TransferPage reloadTransferPage() {
    return open();
  }

  public TransferPage selectAccountForTransactionHistory(Integer accountId) {
    accountForm.selectOptionByValue(String.valueOf(accountId));
    return this;
  }
}
