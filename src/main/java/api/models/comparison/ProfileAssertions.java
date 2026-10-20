package api.models.comparison;

import api.models.ProfileResponse;
import org.assertj.core.api.SoftAssertions;

public class ProfileAssertions {
    private ProfileAssertions() {}

    public static void profileNameChangedTo(
            SoftAssertions softly,
            ProfileResponse profileAfter,
            String expectedName) {

        softly.assertThat(profileAfter.getName())
                .isEqualTo(expectedName);
    }

    public static void profileNameUnchanged(
            SoftAssertions softly,
            ProfileResponse profileBefore,
            ProfileResponse profileAfter) {

        softly.assertThat(profileAfter.getName())
                .isEqualTo(profileBefore.getName());
    }
}
