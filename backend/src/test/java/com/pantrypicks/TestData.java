package com.pantrypicks;

import com.pantrypicks.claim.Claim;
import com.pantrypicks.foodpost.Allergen;
import com.pantrypicks.foodpost.AllergenInfo;
import com.pantrypicks.foodpost.FoodCategory;
import com.pantrypicks.foodpost.FoodPost;
import com.pantrypicks.foodpost.StorageType;
import com.pantrypicks.organization.Organization;
import com.pantrypicks.organization.OrganizationType;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

/** Valid sample objects for tests. Change one field in a test to show what matters. */
public final class TestData {

    public static final Instant NOW = Instant.parse("2027-01-15T17:00:00Z");

    private TestData() {
    }

    public static Organization business() {
        return business("Corner Bakery");
    }

    public static Organization business(String name) {
        return new Organization(OrganizationType.BUSINESS, name, "12 Main St", "Downtown", "555-0100");
    }

    public static Organization pantry() {
        return pantry("Eastside Food Pantry");
    }

    public static Organization pantry(String name) {
        return new Organization(OrganizationType.PANTRY, name, "400 Oak Ave", "Eastside", "555-0199");
    }

    public static FoodPost post(Organization business) {
        return new FoodPost(
                business,
                "Day-old bread",
                FoodCategory.BAKERY,
                "3 boxes, about 40 loaves",
                NOW,
                NOW.plus(Duration.ofHours(3)),
                StorageType.ROOM_TEMP,
                AllergenInfo.contains(Allergen.WHEAT, Allergen.MILK),
                LocalDate.of(2027, 1, 17),
                "Ring the bell at the back door");
    }

    public static Claim claim(FoodPost post, Organization pantry) {
        return new Claim(post, pantry, "Sam Rivera", NOW.plus(Duration.ofHours(1)), "482913", NOW);
    }
}
