package com.pantrypicks.user;

import com.pantrypicks.TestData;
import com.pantrypicks.TestcontainersConfiguration;
import com.pantrypicks.organization.Organization;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class UserRepositoryTest {

    @Autowired
    UserRepository users;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void findsMemberByEmailWithTheirOrganization() {
        Organization pantry = entityManager.persist(TestData.pantry());
        users.saveAndFlush(User.member("Sam@Example.com", "hash", pantry));
        entityManager.clear();

        User loaded = users.findByEmail(User.normalizeEmail("sam@example.COM")).orElseThrow();

        assertThat(loaded.getRole()).isEqualTo(Role.MEMBER);
        assertThat(loaded.getOrganization()).get()
                .extracting(Organization::getName)
                .isEqualTo("Eastside Food Pantry");
    }

    @Test
    void savesAdminWithoutOrganization() {
        users.saveAndFlush(User.admin("admin@example.com", "hash"));

        assertThat(users.existsByEmail("admin@example.com")).isTrue();
    }

    @Test
    void rejectsDuplicateEmail() {
        users.saveAndFlush(User.admin("admin@example.com", "hash"));

        assertThatThrownBy(() -> users.saveAndFlush(User.admin("ADMIN@example.com", "other")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsMemberWithoutOrganization() {
        // The entity can't build this, so go around it to test the database rule.
        var insert = entityManager.getEntityManager().createNativeQuery("""
                insert into app_user (email, password_hash, role, organization_id)
                values ('sam@example.com', 'hash', 'MEMBER', null)
                """);

        assertThatThrownBy(insert::executeUpdate)
                .isInstanceOf(ConstraintViolationException.class)
                .extracting("constraintName")
                .isEqualTo("app_user_role_organization_check");
    }
}
