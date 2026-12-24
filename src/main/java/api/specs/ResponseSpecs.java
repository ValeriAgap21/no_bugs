package api.specs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import java.util.List;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;

public class ResponseSpecs {
  private ResponseSpecs() {}

  private static ResponseSpecBuilder defaultResponseBuilder() {
    return new ResponseSpecBuilder();
  }

  public static ResponseSpecification entityWasCreated() {
    return defaultResponseBuilder().expectStatusCode(HttpStatus.SC_CREATED).build();
  }

  public static ResponseSpecification requestReturnsOK() {
    return defaultResponseBuilder().expectStatusCode(HttpStatus.SC_OK).build();
  }

  public static ResponseSpecification requestReturnsBadRequest(
      String errorKey, List<String> errorValues) {
    return defaultResponseBuilder()
        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
        .expectBody(errorKey, Matchers.containsInAnyOrder(errorValues.toArray()))
        .build();
  }

  public static ResponseSpecification requestReturnsBadRequest(String error) {
    return defaultResponseBuilder()
        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
        .expectBody("message", Matchers.equalTo(error))
        .build();
  }

  public static ResponseSpecification requestReturnsBadRequest() {
    return defaultResponseBuilder().expectStatusCode(HttpStatus.SC_BAD_REQUEST).build();
  }

  public static ResponseSpecification requestReturnsForbidden(String error) {
    return defaultResponseBuilder()
        .expectStatusCode(HttpStatus.SC_FORBIDDEN)
        .expectBody("message", Matchers.equalTo(error))
        .build();
  }

  public static ResponseSpecification requestReturnsUnauthorized() {
    return defaultResponseBuilder()
            .expectStatusCode(HttpStatus.SC_UNAUTHORIZED)
            .build();
  }
}
