package com.hapms.bloodbank.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Tracks a single unit of stored blood. Kept at unit-level granularity
 * (rather than just a per-blood-type count) so each unit's expiration
 * can be tracked individually — critical for a real blood bank, since
 * whole blood typically has a ~42-day shelf life.
 */
@Entity
@Table(name = "blood_inventory")
public class BloodUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "^(A|B|AB|O)[+-]$")
    @Column(nullable = false)
    private String bloodType;

    @NotNull
    private LocalDate collectionDate;

    @NotNull
    private LocalDate expirationDate;

    @Column(nullable = false)
    private Long donorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnitStatus status = UnitStatus.AVAILABLE;

    public enum UnitStatus {
        AVAILABLE, RESERVED, ISSUED, EXPIRED, DISCARDED
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }

    public UnitStatus getStatus() { return status; }
    public void setStatus(UnitStatus status) { this.status = status; }
}
