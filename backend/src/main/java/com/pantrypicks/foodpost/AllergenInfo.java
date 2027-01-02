package com.pantrypicks.foodpost;

import java.util.EnumSet;
import java.util.Set;

/**
 * What a post says about allergens. A post must do exactly one of three
 * things: list the allergens it contains, say it has none, or say they are
 * unknown. This value makes the fourth combination (listed and unknown) impossible.
 *
 * @param allergens the allergens listed; empty for "none" and for "unknown"
 * @param unknown   true when the business doesn't know what the food contains
 */
public record AllergenInfo(Set<Allergen> allergens, boolean unknown) {

    public AllergenInfo {
        if (allergens == null) {
            throw new IllegalArgumentException("allergens is required");
        }
        allergens = Set.copyOf(allergens);
        if (unknown && !allergens.isEmpty()) {
            throw new IllegalArgumentException("Allergens can't be both listed and unknown");
        }
    }

    public static AllergenInfo contains(Allergen first, Allergen... more) {
        return new AllergenInfo(EnumSet.of(first, more), false);
    }

    public static AllergenInfo none() {
        return new AllergenInfo(Set.of(), false);
    }

    public static AllergenInfo unknownAllergens() {
        return new AllergenInfo(Set.of(), true);
    }

    public boolean isNone() {
        return !unknown && allergens.isEmpty();
    }
}
