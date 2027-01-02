package com.pantrypicks.claim;

import com.pantrypicks.common.Require;
import com.pantrypicks.foodpost.FoodPost;
import com.pantrypicks.organization.Organization;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.Optional;

/**
 * A pantry's claim on a post: who is coming, when, and the code they show at
 * pickup. A post may collect several claims over time, but the database
 * allows only one {@link ClaimStatus#ACTIVE} claim per post.
 */
@Entity
@Table(name = "claim")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_post_id", nullable = false)
    private FoodPost foodPost;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pantry_id", nullable = false)
    private Organization pantry;

    @Column(nullable = false)
    private String driverName;

    @Column(nullable = false)
    private Instant expectedArrival;

    @Column(nullable = false)
    private String pickupCode;

    private Instant businessConfirmedAt;

    private Instant pantryConfirmedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    private String rejectionReason;

    @Column(nullable = false)
    private Instant createdAt;

    /**
     * Optimistic lock, so the business and the pantry confirming at the same
     * moment can't overwrite each other's confirmation.
     */
    @Version
    private long version;

    /** For JPA only. */
    protected Claim() {
    }

    /** A new claim is always {@link ClaimStatus#ACTIVE}. */
    public Claim(
            FoodPost foodPost,
            Organization pantry,
            String driverName,
            Instant expectedArrival,
            String pickupCode,
            Instant createdAt) {
        Require.present(pantry, "pantry");
        if (!pantry.isPantry()) {
            throw new IllegalArgumentException("Only a pantry can claim food");
        }
        this.foodPost = Require.present(foodPost, "foodPost");
        this.pantry = pantry;
        this.driverName = Require.text(driverName, "driverName");
        this.expectedArrival = Require.present(expectedArrival, "expectedArrival");
        this.pickupCode = Require.text(pickupCode, "pickupCode");
        this.createdAt = Require.present(createdAt, "createdAt");
        this.status = ClaimStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public FoodPost getFoodPost() {
        return foodPost;
    }

    public Organization getPantry() {
        return pantry;
    }

    public String getDriverName() {
        return driverName;
    }

    public Instant getExpectedArrival() {
        return expectedArrival;
    }

    public String getPickupCode() {
        return pickupCode;
    }

    public Optional<Instant> getBusinessConfirmedAt() {
        return Optional.ofNullable(businessConfirmedAt);
    }

    public Optional<Instant> getPantryConfirmedAt() {
        return Optional.ofNullable(pantryConfirmedAt);
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public Optional<String> getRejectionReason() {
        return Optional.ofNullable(rejectionReason);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getVersion() {
        return version;
    }
}
