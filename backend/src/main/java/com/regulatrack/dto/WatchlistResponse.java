package com.regulatrack.dto;

import com.regulatrack.entity.Watchlist;
import com.regulatrack.enums.WatchlistType;
import java.time.LocalDateTime;

/**
 * Response DTO returning watchlist item details.
 */
public class WatchlistResponse {

    private Long id;
    private WatchlistType type;
    private String value;
    private String reason;
    private String addedBy;
    private LocalDateTime addedAt;

    public WatchlistResponse() {
    }

    public WatchlistResponse(Watchlist item) {
        this.id = item.getId();
        this.type = item.getType();
        this.value = item.getValue();
        this.reason = item.getReason();
        this.addedBy = item.getAddedBy();
        this.addedAt = item.getAddedAt();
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
