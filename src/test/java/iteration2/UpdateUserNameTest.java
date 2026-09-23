package iteration2;

import generators.RandomData;
import iteration1.BaseTest;
import models.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.AdminCreateUserRequester;
import requests.GetProfileRequester;
import requests.UpdateUserNameRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.util.stream.Stream;

public class UpdateUserNameTest extends BaseTest {

    @Test
    public void userCanGetNameTest() {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        ProfileResponse profileResponse = new GetProfileRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        softly.assertThat(profileResponse.getName())
                .isNull();
    }

    @Test
    public void userCanUpdateNameOnValidFormatTest() {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(RandomData.getName())
                .build();

        new UpdateUserNameRequester(
                RequestSpecs.authAsUser(
                             userRequest.getUsername(),
                             userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .put(updateProfileRequest);

        ProfileResponse profileAfterUpdate = new GetProfileRequester(RequestSpecs.authAsUser(
                userRequest.getUsername(),
                userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        softly.assertThat(profileAfterUpdate.getName())
                .isEqualTo(updateProfileRequest.getName());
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

        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        ProfileResponse profileBeforeUpdate = new GetProfileRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(name)
                .build();

        new UpdateUserNameRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsBadRequest(error))
                .put(updateProfileRequest);

        ProfileResponse profileAfterUpdate = new GetProfileRequester(RequestSpecs.authAsUser(
                userRequest.getUsername(),
                userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        softly.assertThat(profileAfterUpdate.getName())
                .isEqualTo(profileBeforeUpdate.getName());

    }

    @Test
    public void userCanNotUpdateNameWithEmptyBodyTest() {

        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        ProfileResponse profileBeforeUpdate = new GetProfileRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .build();

        new UpdateUserNameRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsBadRequest())
                .put(updateProfileRequest);

        ProfileResponse profileAfterUpdate = new GetProfileRequester(RequestSpecs.authAsUser(
                userRequest.getUsername(),
                userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        softly.assertThat(profileAfterUpdate.getName())
                .isEqualTo(profileBeforeUpdate.getName());

    }

    @Test
    public void userCanNotUpdateNameWithNullTest() {

        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .post(userRequest);

        ProfileResponse profileBeforeUpdate = new GetProfileRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(null)
                .build();

        new UpdateUserNameRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponseSpecs.requestReturnsBadRequest())
                .put(updateProfileRequest);

        ProfileResponse profileAfterUpdate = new GetProfileRequester(RequestSpecs.authAsUser(
                userRequest.getUsername(),
                userRequest.getPassword()),
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);

        softly.assertThat(profileAfterUpdate.getName())
                .isEqualTo(profileBeforeUpdate.getName());

    }
}