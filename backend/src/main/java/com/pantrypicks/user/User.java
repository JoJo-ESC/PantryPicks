package com.pantrypicks.user;

import com.pantrypicks.common.Require;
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
import java.util.Locale;
import java.util.Optional;

/**
 * Someone who can sign in. Create one with {@link #member} or {@link #admin},
 * so a member always has an organization and an admin never does.
 */
@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    /** For JPA only. */
    protected User() {
    }

    private User(String email, String passwordHash, Role role, Organization organization) {
        this.email = normalizeEmail(email);
        this.passwordHash = Require.text(passwordHash, "passwordHash");
        this.role = role;
        this.organization = organization;
    }

    public static User member(String email, String passwordHash, Organization organization) {
        return new User(email, passwordHash, Role.MEMBER, Require.present(organization, "organization"));
    }

    public static User admin(String email, String passwordHash) {
        return new User(email, passwordHash, Role.ADMIN, null);
    }

    /** Emails are stored lower case so the unique constraint ignores case. */
    public static String normalizeEmail(String email) {
        return Require.text(email, "email").toLowerCase(Locale.ROOT);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    /** Empty for admins. */
    public Optional<Organization> getOrganization() {
        return Optional.ofNullable(organization);
    }
}
