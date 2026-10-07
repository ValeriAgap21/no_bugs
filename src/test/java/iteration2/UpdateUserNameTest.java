package iteration2;

import generators.RandomModelGenerator;
import iteration1.api.BaseTest;
import models.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import requests.steps.AdminSteps;
import requests.steps.ProfileSteps;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import static models.comparison.ProfileAssertions.*;
import java.util.stream.Stream;

public class UpdateUserNameTest extends BaseTest {

    @Test
    public void userCanGetNameTest() {
        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileResponse = ProfileSteps.getProfile(userRequest);

        softly.assertThat(profileResponse.getName())
                .isNull();
    }

    @Test
    public void userCanUpdateNameOnValidFormatTest() {
        String name = RandomModelGenerator
                .generate(UpdateProfileRequest.class)
                .getName();

        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileSteps.updateProfileName(userRequest, name);

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(userRequest);

        profileNameChangedTo(softly, profileAfterUpdate, name);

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

        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileBeforeUpdate = ProfileSteps.getProfile(userRequest);

        ProfileSteps.tryUpdateProfileNameWithInvalidData(userRequest,name, error);

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(userRequest);

        profileNameUnchanged(softly, profileAfterUpdate, profileBeforeUpdate);

    }

    @Test
    public void userCanNotUpdateNameWithEmptyBodyTest() {

        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileBeforeUpdate = ProfileSteps.getProfile(userRequest);

        new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsBadRequest())
                .put();

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(userRequest);

        profileNameUnchanged(softly, profileAfterUpdate, profileBeforeUpdate);

    }

    @Test
    public void userCanNotUpdateNameWithNullTest() {

        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileBeforeUpdate = ProfileSteps.getProfile(userRequest);

        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(null)
                .build();

        new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsBadRequest())
                .put(updateProfileRequest);

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(userRequest);

        profileNameUnchanged(softly, profileAfterUpdate, profileBeforeUpdate);

    }
}