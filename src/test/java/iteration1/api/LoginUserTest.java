package iteration1.api;

import api.dao.UserDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.models.CreateUserRequest;
import api.models.LoginUserRequest;
import api.requests.steps.DataBaseSteps;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginUserTest {
    @Test
    public void adminCanGenerateAuthTokenTest() {

        LoginUserRequest userRequest = LoginUserRequest.builder()
                        .username("admin")
                        .password("admin")
                        .build();

        new ValidatedCrudRequester<CreateUserRequest>(RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(userRequest);

        UserDao adminDao = DataBaseSteps.getUserByRole("ADMIN");

        assertThat(adminDao.getRole())
                .isEqualTo("ADMIN");

    }
    @Test
    public void userCanGenerateAuthTokenTest() {

        CreateUserRequest userRequest = AdminSteps.createUser();

        UserDao userDao = DataBaseSteps.getUserByRole("USER");

        assertThat(userDao.getRole())
                .isEqualTo("USER");

        new CrudRequester(RequestSpecs.unauthSpec(),
               Endpoint.LOGIN,
               ResponseSpecs.requestReturnsOK())
               .post(LoginUserRequest.builder().username(userRequest.getUsername()).password(userRequest.getPassword()).build())
               .header("Authorization", Matchers.notNullValue());

    }
}
