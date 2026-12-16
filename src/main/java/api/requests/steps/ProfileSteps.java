package api.requests.steps;

import api.models.CreateUserRequest;
import api.models.ProfileResponse;
import api.models.UpdateProfileRequest;
import api.models.comparison.ProfileAssertions;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import org.assertj.core.api.SoftAssertions;

public class ProfileSteps {

    public static ProfileResponse getProfile(CreateUserRequest userRequest) {
        return new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.CUSTOMER_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .get()
                .extract()
                .as(ProfileResponse.class);
    }

    public static void updateProfileName(CreateUserRequest userRequest, String name) {
        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(name)
                .build();

         new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
               Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .put(updateProfileRequest);

    }

    public static void tryUpdateProfileNameWithInvalidData(CreateUserRequest userRequest, String name, String error) {
        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(name)
                .build();

        new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsBadRequest(error))
                .put(updateProfileRequest);

    }

    public static void checkProfileName(
            UserSteps userSteps,
            String expectedName
    ) {
        ProfileResponse profileAfter = userSteps.getProfile();

        SoftAssertions.assertSoftly(softly ->
                ProfileAssertions.profileNameChangedTo(
                        softly, profileAfter, expectedName
                )
        );
    }

    public static void checkProfileNameUnchanged(
            UserSteps userSteps,
            ProfileResponse profileBefore
    ) {
        ProfileResponse profileAfter = userSteps.getProfile();

        SoftAssertions.assertSoftly(softly ->
                ProfileAssertions.profileNameUnchanged(
                        softly, profileBefore, profileAfter
                )
        );
    }
}
