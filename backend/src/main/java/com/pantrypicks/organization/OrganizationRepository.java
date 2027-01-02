package com.pantrypicks.organization;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    /** For the admin screen that lists organizations by approval status. */
    List<Organization> findByApprovalStatusOrderByName(ApprovalStatus approvalStatus);
}
