package iteration2;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

public class TransferTest {
    @BeforeAll
    public static void setupRestAssured() {
        RestAssured.filters(
                List.of(
                        new RequestLoggingFilter(),
                        new ResponseLoggingFilter()
                )
        );
    }

    @Test
    public void userCanGenerateAuthTokenTest() {
        // create user1 by admin
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body(""" 
                      {
                       "username": "kate2000",
                       "password": "Kate2000!",
                       "role": "USER"
                       }
                       """)
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED);


        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(""" 
                      {
                       "username": "kate2000",
                       "password": "Kate2000!"
                       }
                       """)
                .post("http://localhost:4111/api/v1/auth/login")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .header("Authorization", Matchers.notNullValue());


        // create user2 by admin
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body(""" 
                      {
                       "username": "kate2001",
                       "password": "Kate2001!",
                       "role": "USER"
                       }
                       """)
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED);


        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(""" 
                      {
                       "username": "kate2001",
                       "password": "Kate2001!"
                       }
                       """)
                .post("http://localhost:4111/api/v1/auth/login")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .header("Authorization", Matchers.notNullValue());
    }

    @Test
    public void userCanCreateAccountTest() {
        //create account for user 2
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(""" 
                      {
                     
                       }
                       """)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED)
                .body("id", Matchers.notNullValue());
    }

    public static Stream<Arguments> amountForTransferValidData() {
        return Stream.of(
                // amount field validation
                Arguments.of( 1, 3, 0.01),
                Arguments.of( 1, 3, 9999.99),
                Arguments.of( 1, 3, 10000));
    }

    @MethodSource("amountForTransferValidData")
    @ParameterizedTest
    public void userCanMakeTransferWithValidAmountToAnotherAccountTest(int senderAccountId, int receiverAccountId, double amount) {
        float balanceBeforeSender = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 1 + " }.balance");

        float balanceBeforeReceiver = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 3 + " }.balance");

        String requestBody = String.format(
                """ 
                      {
                        "senderAccountId": %d,
                        "receiverAccountId": %d,
                        "amount": %s
                       }
                       """, senderAccountId, receiverAccountId, amount);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 1 + " }.balance",
                        Matchers.equalTo(balanceBeforeReceiver + (float) amount)
                );

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 3 + " }.balance",
                        Matchers.equalTo(balanceBeforeSender - (float) amount)
                );
    }


    public static Stream<Arguments> amountForTransferInvalidData() {
        return Stream.of(
                // amount field validation
                Arguments.of( 1, 3, 0, "Transfer amount must be at least 0.01"),
                Arguments.of( 1, 3, -1, "Transfer amount must be at least 0.01"),
                Arguments.of( 1, 3, 10000.01, "Transfer amount cannot exceed 10000"));
    }

    @MethodSource("amountForTransferInvalidData")
    @ParameterizedTest
    public void userCanNotMakeTransferWithInvalidAmountToAnotherAccountTest(int senderAccountId, int receiverAccountId, double amount, String error) {
        float balanceBeforeSender = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 1 + " }.balance");

        float balanceBeforeReceiver = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 3 + " }.balance");

        String requestBody = String.format(
                """ 
                      {
                        "senderAccountId": %d,
                        "receiverAccountId": %d,
                        "amount": %s
                       }
                       """, senderAccountId, receiverAccountId, amount);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(Matchers.equalTo(error));

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 3 + " }.balance",
                        Matchers.equalTo(balanceBeforeReceiver)
                );

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 1 + " }.balance",
                        Matchers.equalTo(balanceBeforeSender)
                );

    }

    @Test
    public void userCanCreateSecondAccountTest() {
        //create second account for user 1
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(""" 
                      {
                     
                       }
                       """)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED)
                .body("id", Matchers.notNullValue());
    }

    @Test
    public void userCanMakeTransferWithValidAmountToOtherOwnAccountTest() {
        double amount = 100;
        float balanceBeforeSender = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 1 + " }.balance");

        float balanceBeforeReceiver = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 2 + " }.balance");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .body(""" 
                      {
                        "senderAccountId": 1,
                        "receiverAccountId": 2,
                        "amount": 100
                       }
                       """)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);


        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 2 + " }.balance",
                        Matchers.equalTo(balanceBeforeReceiver + (float) amount)
                );

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 1 + " }.balance",
                        Matchers.equalTo(balanceBeforeSender - (float) amount)
                );
    }

    @Test
    public void userCanNotMakeTransferFromOtherUserAccountTest() {
        float balanceBeforeSender = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 2 + " }.balance");

        float balanceBeforeReceiver = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 3 + " }.balance");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .body(""" 
                      {
                        "senderAccountId": 2,
                        "receiverAccountId": 3,
                        "amount": 500
                       }
                       """)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_FORBIDDEN)
                .body(Matchers.equalTo("Unauthorized access to account"));

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 2 + " }.balance",
                        Matchers.equalTo(balanceBeforeSender)
                );

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 3 + " }.balance",
                        Matchers.equalTo(balanceBeforeReceiver)
                );


    }

    @Test
    public void userCanGetInformationAboutHisAccountsTest() {

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDA6S2F0ZTIwMDAh")
                .body(""" 
                      {
                       
                       }
                       """)
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    @Test
    public void userCanNotTransferMoreThanAvailableBalanceToOtherUsersAccountTest() {
        float balanceBeforeSender = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 2 + " }.balance");

        float balanceBeforeReceiver = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 3 + " }.balance");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(""" 

                        {
                        "senderAccountId": 2,
                        "receiverAccountId": 3,
                        "amount": 5000
                      }
                       """)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(Matchers.equalTo("Invalid transfer: insufficient funds or invalid accounts"));;

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 2 + " }.balance",
                        Matchers.equalTo(balanceBeforeSender)
                );

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 3 + " }.balance",
                        Matchers.equalTo(balanceBeforeReceiver)
                );
    }


}
