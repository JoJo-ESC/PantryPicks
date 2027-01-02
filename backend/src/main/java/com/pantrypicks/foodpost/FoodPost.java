package com.pantrypicks.foodpost;

import com.pantrypicks.common.Require;
import com.pantrypicks.organization.Organization;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Surplus food a business has offered. State changes (claim, cancel, expire
 * and so on) are added as methods in Milestone 3; there are no setters.
 */
@Entity
@Table(name = "food_post")
public class FoodPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Organization business;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FoodCategory category;

    /** Free text, such as "3 boxes, about 40". */
    @Column(nullable = false)
    private String quantity;

    @Column(nullable = false)
    private Instant pickupStart;

    @Column(nullable = false)
    private Instant pickupEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StorageType storage;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "food_post_allergen", joinColumns = @JoinColumn(name = "food_post_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "allergen", nullable = false)
    private Set<Allergen> allergens = new HashSet<>();

    @Column(nullable = false)
    private boolean allergensUnknown;

    private LocalDate useBy;

    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostStatus status;

    /**
     * Optimistic lock. When two pantries claim at once, both change this post's
     * status, so the slower transaction fails instead of overwriting the first.
     */
    @Version
    private long version;

    /** For JPA only. */
    protected FoodPost() {
    }

    /**
     * A new post is always {@link PostStatus#AVAILABLE}.
     *
     * @param useBy optional
     * @param notes optional
     */
    public FoodPost(
            Organization business,
            String title,
            FoodCategory category,
            String quantity,
            Instant pickupStart,
            Instant pickupEnd,
            StorageType storage,
            AllergenInfo allergenInfo,
            LocalDate useBy,
            String notes) {
        Require.present(business, "business");
        if (!business.isBusiness()) {
            throw new IllegalArgumentException("Only a business can post food");
        }
        Require.present(pickupStart, "pickupStart");
        Require.present(pickupEnd, "pickupEnd");
        if (!pickupEnd.isAfter(pickupStart)) {
            throw new IllegalArgumentException("Pickup must end after it starts");
        }
        Require.present(allergenInfo, "allergenInfo");

        this.business = business;
        this.title = Require.text(title, "title");
        this.category = Require.present(category, "category");
        this.quantity = Require.text(quantity, "quantity");
        this.pickupStart = pickupStart;
        this.pickupEnd = pickupEnd;
        this.storage = Require.present(storage, "storage");
        this.allergens.addAll(allergenInfo.allergens());
        this.allergensUnknown = allergenInfo.unknown();
        this.useBy = useBy;
        this.notes = Require.optionalText(notes);
        this.status = PostStatus.AVAILABLE;
    }

    public Long getId() {
        return id;
    }

    public Organization getBusiness() {
        return business;
    }

    public String getTitle() {
        return title;
    }

    public FoodCategory getCategory() {
        return category;
    }

    public String getQuantity() {
        return quantity;
    }

    public Instant getPickupStart() {
        return pickupStart;
    }

    public Instant getPickupEnd() {
        return pickupEnd;
    }

    public StorageType getStorage() {
        return storage;
    }

    public AllergenInfo getAllergenInfo() {
        Set<Allergen> copy = allergens.isEmpty() ? EnumSet.noneOf(Allergen.class) : EnumSet.copyOf(allergens);
        return new AllergenInfo(copy, allergensUnknown);
    }

    /** Empty when there is no use-by date. */
    public Optional<LocalDate> getUseBy() {
        return Optional.ofNullable(useBy);
    }

    public Optional<String> getNotes() {
        return Optional.ofNullable(notes);
    }

    public PostStatus getStatus() {
        return status;
    }

    public long getVersion() {
        return version;
    }
}
