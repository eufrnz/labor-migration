package br.com.labor.models;

import br.com.labor.models.Address;
import br.com.labor.models.AuditableEntity;
import br.com.labor.models.AccountType;
import br.com.labor.security.AuthenticatedAccount;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;

/** Fields shared by workers and companies: credentials, contact, onboarding state and address. */
@MappedSuperclass
public abstract class Account extends AuditableEntity {

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "email", length = 100, nullable = false)
    private String email;

    /** Digits only (10 or 11). */
    @Column(name = "phone", length = 11, nullable = false)
    private String phone;

    @Column(name = "password_hash", length = 100, nullable = false)
    private String passwordHash;

    /** Legacy {@code status}: 1 = new account (shows onboarding), 2 = onboarding done. */
    @Column(name = "onboarding_completed", nullable = false)
    private boolean onboardingCompleted;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id")
    private Address address;

    public abstract AccountType type();

    /** Relative path of the profile picture (photo for workers, logo for companies). */
    public abstract String getPicturePath();

    public abstract void setPicturePath(String picturePath);

    public AuthenticatedAccount asPrincipal() {
        return new AuthenticatedAccount(getId(), type());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }

    public void completeOnboarding() {
        this.onboardingCompleted = true;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }
}
