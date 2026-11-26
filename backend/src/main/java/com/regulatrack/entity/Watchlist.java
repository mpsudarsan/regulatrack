package com.regulatrack.entity;

import com.regulatrack.enums.WatchlistType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity storing flagged accounts or national tax IDs (PAN)
 * placed on high-scrutiny surveillance by Administrators.
 */
@Entity
@Table(name = "watchlist", indexes = {
    @Index(name = "idx_watchlist_value", columnList = "watch_value")
})
public class Watchlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WatchlistType type;

    @Column(name = "watch_value", nullable = false, length = 50)
    private String value;

    @Column(length = 255)
    private String reason;

    @Column(nullable = false, length = 50)
    private String addedBy;

    @Column(nullable = false)
    private LocalDateTime addedAt = LocalDateTime.now();

    public Watchlist() {
    }

    public Watchlist(WatchlistType type, String value, String reason, String addedBy) {
        this.type = type;
        this.value = value;
        this.reason = reason;
        this.addedBy = addedBy;
        this.addedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WatchlistType getType() {
        return type;
    }

    public void setType(WatchlistType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getAddedBy() {
        return addedBy;
    }

    public void setAddedBy(String addedBy) {
        this.addedBy = addedBy;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
}
