package iteration2.api;

import api.dao.UserDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.ProfileResponse;
import api.models.UpdateProfileRequest;
import api.requests.steps.DataBaseSteps;
import iteration1.api.BaseTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.AdminSteps;
import api.requests.steps.ProfileSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import java.util.stream.Stream;

import static api.models.comparison.ProfileAssertions.profileNameChangedTo;
import static api.models.comparison.ProfileAssertions.profileNameUnchanged;

public class UpdateUserNameTest extends BaseTest {

    @Test
    public void userCanGetNameTest() {
        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileResponse = ProfileSteps.getProfile(userRequest);

        softly.assertThat(profileResponse.getName())
                .isNull();

        UserDao userDaoAfterUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        softly.assertThat(userDaoAfterUpdate.getName())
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

        UserDao userDaoAfterUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        softly.assertThat(userDaoAfterUpdate.getName())
                .isEqualTo(name);

        DaoAndModelAssertions.assertThat(profileAfterUpdate, userDaoAfterUpdate).match();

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

        UserDao userDaoBeforeUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        ProfileSteps.tryUpdateProfileNameWithInvalidData(userRequest,name, error);

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(userRequest);

        profileNameUnchanged(softly, profileAfterUpdate, profileBeforeUpdate);

        UserDao userDaoAfterUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        softly.assertThat(userDaoAfterUpdate.getName())
                .isEqualTo(userDaoBeforeUpdate.getName());

        DaoAndModelAssertions.assertThat(profileAfterUpdate, userDaoAfterUpdate).match();

    }

    @Test
    public void userCanNotUpdateNameWithEmptyBodyTest() {

        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileBeforeUpdate = ProfileSteps.getProfile(userRequest);

        UserDao userDaoBeforeUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsBadRequest())
                .put();

        ProfileResponse profileAfterUpdate = ProfileSteps.getProfile(userRequest);

        profileNameUnchanged(softly, profileAfterUpdate, profileBeforeUpdate);

        UserDao userDaoAfterUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        softly.assertThat(userDaoAfterUpdate.getName())
                .isEqualTo(userDaoBeforeUpdate.getName());

        DaoAndModelAssertions.assertThat(profileAfterUpdate, userDaoAfterUpdate).match();

    }

    @Test
    public void userCanNotUpdateNameWithNullTest() {

        CreateUserRequest userRequest = AdminSteps.createUser();

        ProfileResponse profileBeforeUpdate = ProfileSteps.getProfile(userRequest);

        UserDao userDaoBeforeUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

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

        UserDao userDaoAfterUpdate = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        softly.assertThat(userDaoAfterUpdate.getName())
                .isEqualTo(userDaoBeforeUpdate.getName());

        DaoAndModelAssertions.assertThat(profileAfterUpdate, userDaoAfterUpdate).match();

    }
}