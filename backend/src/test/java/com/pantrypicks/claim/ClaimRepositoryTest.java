package com.pantrypicks.claim;

import com.pantrypicks.TestData;
import com.pantrypicks.TestcontainersConfiguration;
import com.pantrypicks.foodpost.FoodPost;
import com.pantrypicks.organization.Organization;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import static com.pantrypicks.TestData.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class ClaimRepositoryTest {

    @Autowired
    ClaimRepository claims;

    @Autowired
    TestEntityManager entityManager;

    private FoodPost post;
    private Organization pantry;
    private Organization otherPantry;

    @BeforeEach
    void setUp() {
        post = entityManager.persist(TestData.post(entityManager.persist(TestData.business())));
        pantry = entityManager.persist(TestData.pantry());
        otherPantry = entityManager.persist(TestData.pantry("Westside Pantry"));
    }

    @Test
    void savesAndFindsTheActiveClaimForAPost() {
        Long id = claims.saveAndFlush(TestData.claim(post, pantry)).getId();
        entityManager.clear();

        Claim loaded = claims.findByFoodPostIdAndStatus(post.getId(), ClaimStatus.ACTIVE).orElseThrow();

        assertThat(loaded.getId()).isEqualTo(id);
        assertThat(loaded.getPantry().getName()).isEqualTo("Eastside Food Pantry");
        assertThat(loaded.getDriverName()).isEqualTo("Sam Rivera");
        assertThat(loaded.getPickupCode()).isEqualTo("482913");
        assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
        assertThat(loaded.getVersion()).isZero();
    }

    @Test
    void databaseAllowsOnlyOneActiveClaimPerPost() {
        claims.saveAndFlush(TestData.claim(post, pantry));

        assertThatThrownBy(() -> claims.saveAndFlush(TestData.claim(post, otherPantry)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("claim_one_active_per_post_idx");
    }

    @Test
    void postCanBeClaimedAgainOnceTheEarlierClaimHasEnded() {
        Claim first = claims.saveAndFlush(TestData.claim(post, pantry));
        // Claim has no way to cancel itself until Milestone 3, so end it in SQL.
        setStatus(first, "CANCELLED", null);

        claims.saveAndFlush(TestData.claim(post, otherPantry));

        assertThat(claims.count()).isEqualTo(2);
    }

    @Test
    void databaseRequiresAReasonWhenFoodIsTurnedDown() {
        Claim claim = claims.saveAndFlush(TestData.claim(post, pantry));

        assertThatThrownBy(() -> setStatus(claim, "REJECTED", null))
                .isInstanceOf(ConstraintViolationException.class)
                .extracting("constraintName")
                .isEqualTo("claim_rejection_reason_check");
    }

    private void setStatus(Claim claim, String status, String reason) {
        entityManager.getEntityManager()
                .createNativeQuery("update claim set status = :status, rejection_reason = :reason where id = :id")
                .setParameter("status", status)
                .setParameter("reason", reason)
                .setParameter("id", claim.getId())
                .executeUpdate();
    }
}
