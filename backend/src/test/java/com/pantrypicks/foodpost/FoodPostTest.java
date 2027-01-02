package com.pantrypicks.foodpost;

import com.pantrypicks.TestData;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static com.pantrypicks.TestData.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class FoodPostTest {

    @Test
    void newPostIsAvailable() {
        assertThat(TestData.post(TestData.business()).getStatus()).isEqualTo(PostStatus.AVAILABLE);
    }

    @Test
    void onlyABusinessCanPost() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> TestData.post(TestData.pantry()))
                .withMessage("Only a business can post food");
    }

    @Test
    void pickupMustEndAfterItStarts() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> postWithPickup(NOW, NOW))
                .withMessage("Pickup must end after it starts");
    }

    @Test
    void blankNotesAreStoredAsNoNotes() {
        FoodPost post = new FoodPost(TestData.business(), "Soup", FoodCategory.PREPARED, "2 pots",
                NOW, NOW.plusSeconds(3600), StorageType.HOT, AllergenInfo.none(), null, "   ");

        assertThat(post.getNotes()).isEmpty();
    }

    private static FoodPost postWithPickup(Instant start, Instant end) {
        return new FoodPost(TestData.business(), "Soup", FoodCategory.PREPARED, "2 pots",
                start, end, StorageType.HOT, AllergenInfo.none(), null, null);
    }
}
