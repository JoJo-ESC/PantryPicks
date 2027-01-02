package com.pantrypicks.organization;

import com.pantrypicks.common.Require;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A food business that posts surplus food, or a pantry that claims it. */
@Entity
@Table(name = "organization")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrganizationType type;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus approvalStatus;

    /** For JPA only. */
    protected Organization() {
    }

    /** A new organization always starts out waiting for an admin to approve it. */
    public Organization(OrganizationType type, String name, String address, String area, String phone) {
        this.type = Require.present(type, "type");
        this.name = Require.text(name, "name");
        this.address = Require.text(address, "address");
        this.area = Require.text(area, "area");
        this.phone = Require.text(phone, "phone");
        this.approvalStatus = ApprovalStatus.PENDING;
    }

    public boolean isBusiness() {
        return type == OrganizationType.BUSINESS;
    }

    public boolean isPantry() {
        return type == OrganizationType.PANTRY;
    }

    public Long getId() {
        return id;
    }

    public OrganizationType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getArea() {
        return area;
    }

    public String getPhone() {
        return phone;
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }
}
