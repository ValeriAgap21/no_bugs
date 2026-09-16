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

public class UpdateUserNameTest {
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
    public void userCanGetNameTest() {
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDA6S2F0ZTIwMDAh")
                .body(""" 
                      {
                       
                      }
                       """)
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body("name", Matchers.nullValue());;
    }

    @Test
    public void userCanUpdateNameOnValidFormatTest() {
        String newName = "Ekaterina Petrova";

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(""" 
                        {
                        "name": "Ekaterina Petrova"
                        }
                       """)
                .put("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body("message", Matchers.equalTo("Profile updated successfully"))
                .body("customer.name", Matchers.equalTo("Ekaterina Petrova"));

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body("name", Matchers.equalTo(newName));
    }

    public static Stream<Arguments> userNameInvalidData() {
        return Stream.of(
                Arguments.of("Ekaterina", "Name must contain two words with letters only"),
                Arguments.of("123", "Name must contain two words with letters only"),
                Arguments.of("EkaterinaPetrova", "Name must contain two words with letters only"),
                Arguments.of("Ekaterina Anna Petrova", "Name must contain two words with letters only"),
                Arguments.of(" ", "Name must contain two words with letters only"),
                Arguments.of("Ekaterina Petr0va", "Name must contain two words with letters only"),
                Arguments.of("Ekaterina Petrova!", "Name must contain two words with letters only"),
                Arguments.of("Ekaterina  Petrova", "Name must contain two words with letters only"),
                Arguments.of(" Ekaterina Petrova", "Name must contain two words with letters only"),
                Arguments.of("Ekaterina Petrova ", "Name must contain two words with letters only")
        );
    }

    @MethodSource("userNameInvalidData")
    @ParameterizedTest
    public void userCanNotUpdateTheNameWithInvalidDataTest(String name, String error) {
        String nameBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("name");

        String requestBody = String.format(
                """
                        {
                        "name": "%s"
                        }
                        """, name);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(requestBody)
                .put("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(Matchers.equalTo(error));

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body("name", Matchers.equalTo(nameBefore));
    }

    @Test
    public void userCanNotUpdateNameWithEmptyBodyTest() {
        String nameBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("name");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(""" 
                        {
                        
                        }
                       """)
                .put("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST);


        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body("name", Matchers.equalTo(nameBefore));
    }

    @Test
    public void userCanNotUpdateNameWithNullTest() {
        String nameBefore = given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .path("name");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .body(""" 
                        {
                        "name": null
                        }
                       """)
                .put("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST);

        given()
                .accept(ContentType.JSON)
                .header("Authorization", "Basic a2F0ZTIwMDE6S2F0ZTIwMDEh")
                .get("http://localhost:4111/api/v1/customer/profile")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .body("name", Matchers.equalTo(nameBefore));
    }
}