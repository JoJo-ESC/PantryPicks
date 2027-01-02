package com.pantrypicks.foodpost;

import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AllergenInfoTest {

    @Test
    void listsAllergens() {
        AllergenInfo info = AllergenInfo.contains(Allergen.PEANUTS, Allergen.SOY);

        assertThat(info.allergens()).containsExactlyInAnyOrder(Allergen.PEANUTS, Allergen.SOY);
        assertThat(info.unknown()).isFalse();
        assertThat(info.isNone()).isFalse();
    }

    @Test
    void saysThereAreNone() {
        assertThat(AllergenInfo.none().isNone()).isTrue();
    }

    @Test
    void saysTheyAreUnknown() {
        AllergenInfo info = AllergenInfo.unknownAllergens();

        assertThat(info.unknown()).isTrue();
        assertThat(info.isNone()).isFalse();
    }

    @Test
    void cannotBeListedAndUnknownAtOnce() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AllergenInfo(Set.of(Allergen.MILK), true));
    }
}
