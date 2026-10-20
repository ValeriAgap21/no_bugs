package iteration2.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import io.restassured.internal.ValidatableResponseOptionsImpl;
import models.AccountResponse;
import models.CreateUserRequest;
import models.LoginUserRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import requests.steps.AccountSteps;
import requests.steps.AdminSteps;
import requests.steps.DepositSteps;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import org.assertj.core.api.SoftAssertions;

import java.util.Map;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class TransferTest {
    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = "http://localhost:4444/wd/hub";
        Configuration.baseUrl = "http://192.168.11.55:3000";
        Configuration.browserSize = "1920x1080";

        Configuration.browserCapabilities.setCapability("selenoid:options",
                Map.of("enableVNC", true,
                        "enableLog", true));

    }

    @Test
    public void userCanMakeTransferWithValidAmountToAnotherAccountTest() {
        double deposit = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(sender.getUsername()).password(sender.getPassword()).build())
                .extract()
                .header("Authorization");

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDD04 Make a Transfer")).click();

        $(Selectors.byText("\uD83C\uDD95 New Transfer")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).shouldBe(Condition.visible);

        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byAttribute("placeholder", "Enter recipient account number")).setValue(String.valueOf("ACC"+accountBeforeTransferForReceiver.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("100.00");
        $(Selectors.byId("confirmCheck")).click();
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("✅ Successfully transferred $100.00 to account ACC" + accountBeforeTransferForReceiver.getId() + "!");
        alert.accept();

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance() - 100.00);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance() + 100.00);


    }

    @Test
    public void userCanRepeatTransferOperationFromHistoryTest() {
        double deposit = 5000.0;
        SoftAssertions softly = new SoftAssertions();

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(sender.getUsername()).password(sender.getPassword()).build())
                .extract()
                .header("Authorization");

        open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        open("/dashboard");

        $(Selectors.byText("\uD83D\uDD04 Make a Transfer")).click();

        $(Selectors.byText("\uD83C\uDD95 New Transfer")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).shouldBe(Condition.visible);

        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byAttribute("placeholder", "Enter recipient account number")).setValue(String.valueOf("ACC"+accountBeforeTransferForReceiver.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("100.00");
        $(Selectors.byId("confirmCheck")).click();
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        softly.assertThat(alertText).contains("✅ Successfully transferred $100.00 to account ACC" + accountBeforeTransferForReceiver.getId() + "!");
        alert.accept();

        refresh();

        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).click();

        $(Selectors.byText("Matching Transactions")).shouldBe(Condition.visible);

        $(Selectors.byXpath("//li[contains(., 'TRANSFER_OUT - $100.00')]//button[contains(., 'Repeat')]"))
                .click();

        $(Selectors.byClassName("modal-content")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Repeat Transfer")).shouldBe(Condition.visible);

        $(Selectors.byText("-- Choose an account --")).click();
        $(Selectors.byCssSelector("select.form-control")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byId("confirmCheck")).click();
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alertForRepeat = switchTo().alert();
        String alertTextForRepeat = alertForRepeat.getText();

        softly.assertThat(alertTextForRepeat).contains("✅ Transfer of $100 successful from Account " + accountBeforeTransferForSender.getId() + " to " + accountBeforeTransferForReceiver.getId() + "!");
        alertForRepeat.accept();

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance() - 100.00);

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance() + 100.00);


    }

    @Test
    public void userCanNotMakeTransferWithoutConfirmationTest() {
        double deposit = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(sender.getUsername()).password(sender.getPassword()).build())
                .extract()
                .header("Authorization");

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDD04 Make a Transfer")).click();

        $(Selectors.byText("\uD83C\uDD95 New Transfer")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).shouldBe(Condition.visible);

        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byAttribute("placeholder", "Enter recipient account number")).setValue(String.valueOf("ACC"+accountBeforeTransferForReceiver.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("100.00");
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("❌ Please fill all fields and confirm.");
        alert.accept();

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

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(sender.getUsername()).password(sender.getPassword()).build())
                .extract()
                .header("Authorization");

        open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        open("/dashboard");

        $(Selectors.byText("\uD83D\uDD04 Make a Transfer")).click();

        $(Selectors.byText("\uD83C\uDD95 New Transfer")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).shouldBe(Condition.visible);

        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byAttribute("placeholder", "Enter recipient account number")).setValue(String.valueOf("ACC"+accountBeforeTransferForReceiver.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("100.00");
        $(Selectors.byId("confirmCheck")).click();
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("✅ Successfully transferred $100.00 to account ACC" + accountBeforeTransferForReceiver.getId() + "!");
        alert.accept();

        refresh();

        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).click();

        $(Selectors.byText("Matching Transactions")).shouldBe(Condition.visible);

        $(Selectors.byXpath("//li[contains(., 'TRANSFER_OUT - $100.00')]//button[contains(., 'Repeat')]"))
                .click();

        $(Selectors.byClassName("modal-content")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Repeat Transfer")).shouldBe(Condition.visible);

        $(Selectors.byText("-- Choose an account --")).click();
        $(Selectors.byCssSelector("select.form-control")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));

        $(Selectors.byText("🚀 Send Transfer"))
                .shouldBe(Condition.disabled);

    }

    @Test
    public void userCanNotMakeTransferMoreAvailableBalanceTest() {
        double deposit = 5000.0;

        CreateUserRequest sender = AdminSteps.createUser();
        CreateUserRequest receiver = AdminSteps.createUser();

        AccountResponse senderAccount = AccountSteps.createAccount(sender);

        DepositSteps.makeDeposit(sender, senderAccount.getId(), deposit);

        AccountResponse accountBeforeTransferForSender = AccountSteps.getAccounts(sender, senderAccount.getId());

        AccountResponse receiverAccount = AccountSteps.createAccount(receiver);

        AccountResponse accountBeforeTransferForReceiver = AccountSteps.getAccounts(receiver, receiverAccount.getId());

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(sender.getUsername()).password(sender.getPassword()).build())
                .extract()
                .header("Authorization");

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDD04 Make a Transfer")).click();

        $(Selectors.byText("\uD83C\uDD95 New Transfer")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).shouldBe(Condition.visible);

        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byAttribute("placeholder", "Enter recipient account number")).setValue(String.valueOf("ACC"+accountBeforeTransferForReceiver.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("5000.01");
        $(Selectors.byId("confirmCheck")).click();
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("❌ Error: Invalid transfer: insufficient funds or invalid accounts");
        alert.accept();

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

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(sender.getUsername()).password(sender.getPassword()).build())
                .extract()
                .header("Authorization");

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDD04 Make a Transfer")).click();

        $(Selectors.byText("\uD83C\uDD95 New Transfer")).shouldBe(Condition.visible);
        $(Selectors.byText("\uD83D\uDD01 Transfer Again")).shouldBe(Condition.visible);

        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeTransferForSender.getId()));
        $(Selectors.byAttribute("placeholder", "Enter recipient account number")).setValue(String.valueOf("ACC"+accountBeforeTransferForReceiver.getId()));

        $(Selectors.byId("confirmCheck")).click();
        $(Selectors.byText("\uD83D\uDE80 Send Transfer")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("❌ Please fill all fields and confirm.");
        alert.accept();

        AccountResponse accountAfterTransferForSender = AccountSteps.getAccounts(sender, accountBeforeTransferForSender.getId());

        assertThat(accountAfterTransferForSender.getBalance())
                .isEqualTo(accountBeforeTransferForSender.getBalance());

        AccountResponse accountAfterTransferForReceiver = AccountSteps.getAccounts(receiver, accountBeforeTransferForReceiver.getId());

        assertThat(accountAfterTransferForReceiver.getBalance())
                .isEqualTo(accountBeforeTransferForReceiver.getBalance());


    }

}
