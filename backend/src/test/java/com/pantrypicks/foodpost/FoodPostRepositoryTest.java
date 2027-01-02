package com.pantrypicks.foodpost;

import com.pantrypicks.TestData;
import com.pantrypicks.TestcontainersConfiguration;
import com.pantrypicks.organization.Organization;
import java.time.Duration;
import java.time.LocalDate;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import static com.pantrypicks.TestData.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class FoodPostRepositoryTest {

    @Autowired
    FoodPostRepository posts;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void savesAndLoadsAPostWithItsAllergens() {
        Organization business = entityManager.persist(TestData.business());
        Long id = posts.saveAndFlush(TestData.post(business)).getId();
        entityManager.clear();

        FoodPost loaded = posts.findById(id).orElseThrow();

        assertThat(loaded.getBusiness().getName()).isEqualTo("Corner Bakery");
        assertThat(loaded.getTitle()).isEqualTo("Day-old bread");
        assertThat(loaded.getCategory()).isEqualTo(FoodCategory.BAKERY);
        assertThat(loaded.getQuantity()).isEqualTo("3 boxes, about 40 loaves");
        assertThat(loaded.getPickupStart()).isEqualTo(NOW);
        assertThat(loaded.getPickupEnd()).isEqualTo(NOW.plus(Duration.ofHours(3)));
        assertThat(loaded.getStorage()).isEqualTo(StorageType.ROOM_TEMP);
        assertThat(loaded.getAllergenInfo()).isEqualTo(AllergenInfo.contains(Allergen.WHEAT, Allergen.MILK));
        assertThat(loaded.getUseBy()).contains(LocalDate.of(2027, 1, 17));
        assertThat(loaded.getNotes()).contains("Ring the bell at the back door");
        assertThat(loaded.getStatus()).isEqualTo(PostStatus.AVAILABLE);
        assertThat(loaded.getVersion()).isZero();
    }

    @Test
    void keepsUnknownAllergensApartFromNone() {
        Organization business = entityManager.persist(TestData.business());
        Long unknownId = posts.save(postWith(business, AllergenInfo.unknownAllergens())).getId();
        Long noneId = posts.save(postWith(business, AllergenInfo.none())).getId();
        posts.flush();
        entityManager.clear();

        assertThat(posts.findById(unknownId).orElseThrow().getAllergenInfo().unknown()).isTrue();
        assertThat(posts.findById(noneId).orElseThrow().getAllergenInfo().isNone()).isTrue();
    }

    @Test
    void databaseRejectsPickupWindowThatEndsBeforeItStarts() {
        Organization business = entityManager.persist(TestData.business());
        Long id = posts.saveAndFlush(TestData.post(business)).getId();

        var update = entityManager.getEntityManager()
                .createNativeQuery("update food_post set pickup_end = pickup_start - interval '1 hour' where id = :id")
                .setParameter("id", id);

        assertThatThrownBy(update::executeUpdate)
                .isInstanceOf(ConstraintViolationException.class)
                .extracting("constraintName")
                .isEqualTo("food_post_pickup_window_check");
    }

    private static FoodPost postWith(Organization business, AllergenInfo allergens) {
        return new FoodPost(business, "Soup", FoodCategory.PREPARED, "2 pots",
                NOW, NOW.plus(Duration.ofHours(2)), StorageType.HOT, allergens, null, null);
    }
}
