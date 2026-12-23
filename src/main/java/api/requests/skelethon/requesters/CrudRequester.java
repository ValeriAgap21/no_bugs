package api.requests.skelethon.requesters;

import static io.restassured.RestAssured.given;

import api.configs.Config;
import api.models.BaseModel;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.HttpRequest;
import api.requests.skelethon.interfaces.CrudEndpointInterface;
import api.requests.skelethon.interfaces.GetAllEndpointInterface;
import common.helpers.StepLogger;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

public class CrudRequester extends HttpRequest
    implements CrudEndpointInterface, GetAllEndpointInterface {
  private final static String API_VERSION = Config.getProperty("apiVersion");

  public CrudRequester(
      RequestSpecification requestSpecification,
      Endpoint endpoint,
      ResponseSpecification responseSpecification) {
    super(requestSpecification, endpoint, responseSpecification);
  }

  @Override
  public ValidatableResponse post(BaseModel model) {
    return StepLogger.log("POST request to " + endpoint.getUrl(), () -> {
    var body = model == null ? "" : model;

    return given()
        .spec(requestSpecification)
        .body(body)
        .post(API_VERSION + endpoint.getUrl())
        .then()
        .assertThat()
        .spec(responseSpecification);
    });
  }

  @Override
  public ValidatableResponse post() {
    return post(null);
  }

  @Override
  public Object get(Integer id) {
    return null;
  }

  @Override
  public ValidatableResponse get() {
    return given()
        .spec(requestSpecification)
        .get(API_VERSION + endpoint.getUrl())
        .then()
        .assertThat()
        .spec(responseSpecification);
  }

  @Override
  public ValidatableResponse put(BaseModel model) {
    var body = model == null ? "" : model;

    return given()
        .spec(requestSpecification)
        .body(body)
        .put(API_VERSION + endpoint.getUrl())
        .then()
        .assertThat()
        .spec(responseSpecification);
  }

  @Override
  public ValidatableResponse put() {
    return put(null);
  }

  @Override
  public Object delete(long id) {
    return null;
  }

  @Override
  public ValidatableResponse getAll(Class<?> clazz) {
    return given()
        .spec(requestSpecification)
        .get(API_VERSION + endpoint.getUrl())
        .then()
        .assertThat()
        .spec(responseSpecification);
  }
}
