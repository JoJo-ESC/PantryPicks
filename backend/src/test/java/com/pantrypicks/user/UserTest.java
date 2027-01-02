package com.pantrypicks.user;

import com.pantrypicks.TestData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class UserTest {

    @Test
    void memberBelongsToAnOrganization() {
        User user = User.member("sam@example.com", "hash", TestData.pantry());

        assertThat(user.getRole()).isEqualTo(Role.MEMBER);
        assertThat(user.getOrganization()).isPresent();
    }

    @Test
    void memberWithoutOrganizationIsRejected() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> User.member("sam@example.com", "hash", null))
                .withMessageContaining("organization");
    }

    @Test
    void adminHasNoOrganization() {
        User admin = User.admin("admin@example.com", "hash");

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getOrganization()).isEmpty();
    }

    @Test
    void emailIsTrimmedAndLowerCased() {
        assertThat(User.admin("  Admin@Example.COM ", "hash").getEmail()).isEqualTo("admin@example.com");
    }
}
