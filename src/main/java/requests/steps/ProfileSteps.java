package requests.steps;

import models.CreateUserRequest;
import models.ProfileResponse;
import models.UpdateProfileRequest;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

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
}
