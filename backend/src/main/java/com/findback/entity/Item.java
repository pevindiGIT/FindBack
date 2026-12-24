package com.findback.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_code", nullable = false, updatable = false)
    private String publicCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ItemType type;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String location;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(nullable = false)
    private String description;

    // Private: never exposed by public responses.
    @Column(nullable = false)
    private String contact;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status;

    // The user who reported the item (null only for rows older than auth).
    @Column(name = "reported_by")
    private Long reportedBy;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Item() {
    }

    // A new LOST item starts as LOST, a new FOUND item starts as FOUND.
    public Item(String publicCode, ItemType type, String name, String category,
                String location, LocalDate eventDate, String description,
                String contact) {
        this(publicCode, type, name, category, location, eventDate,
                description, contact, null);
    }

    public Item(String publicCode, ItemType type, String name, String category,
                String location, LocalDate eventDate, String description,
                String contact, Long reportedBy) {

        this.reportedBy = reportedBy;
        this.publicCode = publicCode;
        this.type = type;
        this.name = name;
        this.category = category;
        this.location = location;
        this.eventDate = eventDate;
        this.description = description;
        this.contact = contact;
        this.status = type == ItemType.LOST ? ItemStatus.LOST : ItemStatus.FOUND;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }

    public String getPublicCode() { return publicCode; }

    public ItemType getType() { return type; }

    public String getName() { return name; }

    public String getCategory() { return category; }

    public String getLocation() { return location; }

    public LocalDate getEventDate() { return eventDate; }

    public String getDescription() { return description; }

    public String getContact() { return contact; }

    public ItemStatus getStatus() { return status; }

    public void setStatus(ItemStatus status) { this.status = status; }

    public Long getReportedBy() { return reportedBy; }

    public Instant getCreatedAt() { return createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
}
