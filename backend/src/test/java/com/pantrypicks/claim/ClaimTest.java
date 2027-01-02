package com.pantrypicks.claim;

import com.pantrypicks.TestData;
import com.pantrypicks.foodpost.FoodPost;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ClaimTest {

    private final FoodPost post = TestData.post(TestData.business());

    @Test
    void newClaimIsActiveAndUnconfirmed() {
        Claim claim = TestData.claim(post, TestData.pantry());

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.ACTIVE);
        assertThat(claim.getBusinessConfirmedAt()).isEmpty();
        assertThat(claim.getPantryConfirmedAt()).isEmpty();
        assertThat(claim.getRejectionReason()).isEmpty();
    }

    @Test
    void onlyAPantryCanClaim() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> TestData.claim(post, TestData.business("Other Cafe")))
                .withMessage("Only a pantry can claim food");
    }
}
