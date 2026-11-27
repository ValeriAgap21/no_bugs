package iteration1.api;
import api.constants.FraudDecision;
import api.constants.FraudReason;
import api.constants.TransferMessage;
import api.generators.RandomData;
import api.models.*;
import api.models.comparison.AccountAssertions;
import api.models.comparison.ModelAssertions;
import api.requests.steps.UserSteps;
import common.annotations.UserSession;
import common.extensions.FraudCheckWireMockExtension;
import common.extensions.UserSessionExtension;
import common.storage.SessionStorage;
import common.annotations.FraudCheckMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;


@ExtendWith({FraudCheckWireMockExtension.class, UserSessionExtension.class,})
public class TransferWithFraudCheckTest extends BaseTest {


    private UserSteps sender;
    private UserSteps receiver;

    private AccountResponse senderAccount;
    private AccountResponse receiverAccount;

    private AccountResponse senderBeforeTransfer;
    private AccountResponse receiverBeforeTransfer;

    private double amount;

    private TransferResponse.TransferResponseBuilder expectedTransferResponse() {
        return TransferResponse.builder()
                .amount(amount)
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(receiverAccount.getId());
    }

    @BeforeEach
    public void prepareTransferData() {
        double deposit = RandomData.getValidDepositAmount();
        amount = RandomData.getValidTransferAmount(deposit);

        sender = SessionStorage.getSteps(1);
        receiver = SessionStorage.getSteps(2);

        senderAccount = sender.createAccount();
        receiverAccount = receiver.createAccount();

        sender.makeDepositWithFraudCheck(senderAccount.getId(), deposit);

        senderBeforeTransfer = sender.getAccount(senderAccount.getId());
        receiverBeforeTransfer = receiver.getAccount(receiverAccount.getId());
    }

    private void assertBalancesUnchanged() {
        AccountResponse senderAfterTransfer =
                sender.getAccount(senderAccount.getId());

        AccountResponse receiverAfterTransfer =
                receiver.getAccount(receiverAccount.getId());

        AccountAssertions.accountBalanceUnchanged(
                softly, senderBeforeTransfer, senderAfterTransfer);

        AccountAssertions.accountBalanceUnchanged(
                softly, receiverBeforeTransfer, receiverAfterTransfer);
    }

    @Test
   @FraudCheckMock(
            status = "SUCCESS",
            decision = "APPROVED",
            riskScore = 0.2,
            reason = "Low risk transaction",
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    @UserSession(value = 2)
    public void transferWithFraudCheckApproveTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.APPROVED)
                .message(TransferMessage.APPROVED)
                .fraudRiskScore(FraudReason.LOW_RISK_SCORE)
                .fraudReason(FraudReason.LOW_RISK)
                .requiresManualReview(false)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        AccountResponse senderAfterTransfer = sender.getAccount(senderAccount.getId());

        AccountResponse receiverAfterTransfer = receiver.getAccount(receiverAccount.getId());

        AccountAssertions.accountBalanceDecreasedBy(softly, senderBeforeTransfer, senderAfterTransfer, amount);

        AccountAssertions.accountBalanceIncreasedBy(softly, receiverBeforeTransfer, receiverAfterTransfer, amount);
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "BLOCKED",
            riskScore = 0.9,
            reason = "High risk transaction",
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    @UserSession(value = 2)
    public void transferWithFraudCheckBlockedTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.BLOCKED)
                .message(TransferMessage.BLOCKED)
                .fraudRiskScore(FraudReason.HIGH_RISK_SCORE)
                .fraudReason(FraudReason.HIGH_RISK)
                .requiresManualReview(false)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }


    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "REVIEW_REQUIRED",
            riskScore = 0.6,
            reason = "Manual check required",
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    @UserSession(value = 2)
    public void transferWithFraudCheckReviewRequiredTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.MANUAL_REVIEW_REQUIRED)
                .message(TransferMessage.MANUAL_REVIEW_REQUIRED)
                .fraudRiskScore(FraudReason.MEDIUM_RISK_SCORE)
                .fraudReason(FraudReason.MANUAL_CHECK_REQUIRED)
                .requiresManualReview(false)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "REVIEW_REQUIRED",
            riskScore = 0.6,
            reason = "Manual check required",
            requiresManualReview = true,
            additionalVerificationRequired = false
    )
    @UserSession(value = 2)
    public void transferWithFraudCheckRequiresManualReviewTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.MANUAL_REVIEW_REQUIRED)
                .message(TransferMessage.MANUAL_REVIEW_REQUIRED)
                .fraudRiskScore(FraudReason.MEDIUM_RISK_SCORE)
                .fraudReason(FraudReason.MANUAL_CHECK_REQUIRED)
                .requiresManualReview(true)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "VERIFICATION_REQUIRED",
            riskScore = 0.6,
            reason = "Additional verification required",
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    @UserSession(value = 2)
    public void transferWithFraudCheckVerificationRequiredTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.VERIFICATION_REQUIRED)
                .message(TransferMessage.VERIFICATION_REQUIRED)
                .fraudRiskScore(FraudReason.MEDIUM_RISK_SCORE)
                .fraudReason(FraudReason.VERIFICATION_REQUIRED)
                .requiresManualReview(false)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "VERIFICATION_REQUIRED",
            riskScore = 0.6,
            reason = "Additional verification required",
            requiresManualReview = false,
            additionalVerificationRequired = true
    )
    @UserSession(value = 2)
    public void transferWithFraudCheckAdditionalVerificationRequiredTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.VERIFICATION_REQUIRED)
                .message(TransferMessage.VERIFICATION_REQUIRED)
                .fraudRiskScore(FraudReason.MEDIUM_RISK_SCORE)
                .fraudReason(FraudReason.VERIFICATION_REQUIRED)
                .requiresManualReview(false)
                .requiresVerification(true)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }

    @Test
    @FraudCheckMock(httpStatus = 500)
    @UserSession(value = 2)
    public void transferWithFraudCheckStatusCodeTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.MANUAL_REVIEW_REQUIRED)
                .message(TransferMessage.MANUAL_REVIEW_REQUIRED)
                .fraudRiskScore(0.5)
                .requiresManualReview(true)
                .requiresVerification(false)
                .build();

        softly.assertThat(actualResponse)
                .usingRecursiveComparison()
                .ignoringFields("fraudReason", "transactionId")
                .isEqualTo(expectedResponse);

        softly.assertThat(actualResponse.getFraudReason())
                .startsWith(FraudReason.UNEXPECTED_ERROR.formatted(500));

        assertBalancesUnchanged();
    }


    @Test
    @FraudCheckMock(delayMs = 7000)
    @UserSession(value = 2)
    public void transferWithFraudCheckTimeoutTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.MANUAL_REVIEW_REQUIRED)
                .message(TransferMessage.MANUAL_REVIEW_REQUIRED)
                .fraudRiskScore(0.2)
                .fraudReason(FraudReason.SERVICE_UNAVAILABLE)
                .requiresManualReview(true)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }

    @Test
    @FraudCheckMock(connectionError = true)
    @UserSession(value = 2)
    public void transferWithFraudCheckConnectionErrorTest() {

        TransferResponse actualResponse = sender.transferWithFraudCheck(senderAccount.getId(), receiverAccount.getId(), amount);

        softly.assertThat(actualResponse).isNotNull();

        TransferResponse expectedResponse = expectedTransferResponse()
                .status(FraudDecision.MANUAL_REVIEW_REQUIRED)
                .message(TransferMessage.MANUAL_REVIEW_REQUIRED)
                .fraudRiskScore(0.5)
                .fraudReason(FraudReason.SERVICE_UNAVAILABLE)
                .requiresManualReview(true)
                .requiresVerification(false)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        assertBalancesUnchanged();
    }

}