package com.pantrypicks.claim;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    /** The claim currently holding a post, if any. Milestone 3 uses it. */
    Optional<Claim> findByFoodPostIdAndStatus(Long foodPostId, ClaimStatus status);
}
