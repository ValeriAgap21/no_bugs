package iteration2;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

public class DepositTest {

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
                       "username": "kate200",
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

    }



    @Test
    public void userCanCreateAccountTest() {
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

    public static Stream<Arguments> amountForDepositValidData() {
        return Stream.of(
                // amount field validation
                Arguments.of( 3, 0.01),
                Arguments.of( 3, 4999.99),
                Arguments.of( 3, 5000));
    }

    @MethodSource("amountForDepositValidData")
    @ParameterizedTest
    public void userCanMakeDepositWithValidAmountTest(int id, double balance) {
        float balanceBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + id + " }.balance");

        String requestBody = String.format(
                """ 
                      {
                        "id": %d,
                        "balance": %s
                       }
                       """, id, balance);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/deposit")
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
                        "find { it.id == " + id + " }.balance",
                        Matchers.equalTo(balanceBefore + (float) balance)
                );
    }


    public static Stream<Arguments> amountForDepositInvalidData() {
        return Stream.of(
                // amount field validation
                Arguments.of( 3, 0, "Deposit amount must be at least 0.01"),
                Arguments.of( 3, -1, "Deposit amount must be at least 0.01"),
                Arguments.of( 3, 5000.01, "Deposit amount cannot exceed 5000"));
    }

    @MethodSource("amountForDepositInvalidData")
    @ParameterizedTest
    public void userCanNotMakeDepositWithInvalidAmountTest(int id, double balance, String error) {
        float balanceBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + id + " }.balance");

        String requestBody = String.format(
                """ 
                      {
                        "id": %d,
                        "balance": %s
                       }
                       """, id, balance);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/deposit")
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
                        "find { it.id == " + id + " }.balance",
                        Matchers.equalTo(balanceBefore)
                );
    }

    @Test
    public void userCanNotMakeDepositWithNullAmountTest() {

        float balanceBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 3 + " }.balance");

        String requestBody = """
            {
              "id": 3,
              "balance": null
            }
            """;

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST);

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body(
                        "find { it.id == " + 3 + " }.balance",
                        Matchers.equalTo(balanceBefore)
                );
    }

    @Test
    public void userCanNotMakeDepositToAnotherUsersAccountTest() {

        float balanceBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .get("http://localhost:4111/api/v1/customer/accounts")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("find { it.id == " + 1 + " }.balance");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body("""
            {
              "id": 1,
              "balance": 3000
            }
            """)
                .post("http://localhost:4111/api/v1/accounts/deposit")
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
                        "find { it.id == " + 1 + " }.balance",
                        Matchers.equalTo(balanceBefore)
                );
    }

    @Test
    public void userCanNotMakeDepositToNonExistingAccountTest() {

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic cGFzaGExOTk4MTpQYXNoYTE5OTgh")
                .body("""
            {
              "id": 99999,
              "balance": 1000
            }
            """)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_FORBIDDEN)
                .body(Matchers.equalTo("Unauthorized access to account"));

        // impossible to check with GET nonExistingAccount
    }
}
