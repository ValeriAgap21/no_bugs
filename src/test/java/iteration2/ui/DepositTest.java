package iteration2.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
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
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.util.Map;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class DepositTest {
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
    public void userCanMakeDepositWithValidAmountTest() {
        CreateUserRequest user = AdminSteps.createUser();

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(user.getUsername()).password(user.getPassword()).build())
                .extract()
                .header("Authorization");

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(user);

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDCB0 Deposit Money")).click();

        //I'll check 'Select Account' text also, that sure that new page is opened, because Deposit Money text exists on previous one also
        $(Selectors.byText("\uD83D\uDCB0 Deposit Money")).shouldBe(Condition.visible);
        $(Selectors.byText("Select Account:")).shouldBe(Condition.visible);

        $(Selectors.byText("-- Choose an account --")).click();
        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeDeposit.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("100.00");
        $(Selectors.byText("\uD83D\uDCB5 Deposit")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("✅ Successfully deposited $100.00 to account ACC" + accountBeforeDeposit.getId() + "!");
        alert.accept();

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(user, accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance() + 100.00);
    }

    @Test
    public void userCanNotMakeDepositWithMoreThanMaxSum() {
        CreateUserRequest user = AdminSteps.createUser();

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(user.getUsername()).password(user.getPassword()).build())
                .extract()
                .header("Authorization");

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(user);

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDCB0 Deposit Money")).click();

        //I'll check 'Select Account' text also, that sure that new page is opened, because Deposit Money text exists on previous one also
        $(Selectors.byText("\uD83D\uDCB0 Deposit Money")).shouldBe(Condition.visible);
        $(Selectors.byText("Select Account:")).shouldBe(Condition.visible);

        $(Selectors.byText("-- Choose an account --")).click();
        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeDeposit.getId()));

        $(Selectors.byAttribute("placeholder", "Enter amount")).setValue("5000.01");
        $(Selectors.byText("\uD83D\uDCB5 Deposit")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("❌ Please deposit less or equal to 5000$.");
        alert.accept();

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(user, accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());
    }

    @Test
    public void userCanNotMakeDepositWithEmptyAmountField() {
        CreateUserRequest user = AdminSteps.createUser();

        String userAuthHeader = new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(LoginUserRequest.builder().username(user.getUsername()).password(user.getPassword()).build())
                .extract()
                .header("Authorization");

        AccountResponse accountBeforeDeposit = AccountSteps.createAccount(user);

        Selenide.open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);

        Selenide.open("/dashboard");

        $(Selectors.byText("\uD83D\uDCB0 Deposit Money")).click();

        //I'll check 'Select Account' text also, that sure that new page is opened, because Deposit Money text exists on previous one also
        $(Selectors.byText("\uD83D\uDCB0 Deposit Money")).shouldBe(Condition.visible);
        $(Selectors.byText("Select Account:")).shouldBe(Condition.visible);

        $(Selectors.byText("-- Choose an account --")).click();
        $(Selectors.byClassName("account-selector")).selectOptionByValue(String.valueOf(accountBeforeDeposit.getId()));

        $(Selectors.byText("\uD83D\uDCB5 Deposit")).click();

        Alert alert = switchTo().alert();
        String alertText = alert.getText();

        assertThat(alertText).contains("❌ Please enter a valid amount.");
        alert.accept();

        AccountResponse accountAfterDeposit = AccountSteps.getAccounts(user, accountBeforeDeposit.getId());

        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountBeforeDeposit.getBalance());
    }
}
