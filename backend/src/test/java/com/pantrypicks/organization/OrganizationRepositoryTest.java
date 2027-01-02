package com.pantrypicks.organization;

import com.pantrypicks.TestData;
import com.pantrypicks.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class OrganizationRepositoryTest {

    @Autowired
    OrganizationRepository organizations;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void savesAndLoadsAnOrganization() {
        Long id = organizations.saveAndFlush(TestData.business()).getId();
        entityManager.clear();

        Organization loaded = organizations.findById(id).orElseThrow();

        assertThat(loaded.getType()).isEqualTo(OrganizationType.BUSINESS);
        assertThat(loaded.getName()).isEqualTo("Corner Bakery");
        assertThat(loaded.getAddress()).isEqualTo("12 Main St");
        assertThat(loaded.getArea()).isEqualTo("Downtown");
        assertThat(loaded.getPhone()).isEqualTo("555-0100");
        assertThat(loaded.getApprovalStatus()).isEqualTo(ApprovalStatus.PENDING);
    }

    @Test
    void findsOrganizationsByApprovalStatusSortedByName() {
        organizations.save(TestData.pantry("Westside Pantry"));
        organizations.save(TestData.business("Acme Grocery"));
        organizations.flush();

        assertThat(organizations.findByApprovalStatusOrderByName(ApprovalStatus.PENDING))
                .extracting(Organization::getName)
                .containsExactly("Acme Grocery", "Westside Pantry");
        assertThat(organizations.findByApprovalStatusOrderByName(ApprovalStatus.APPROVED)).isEmpty();
    }
}
