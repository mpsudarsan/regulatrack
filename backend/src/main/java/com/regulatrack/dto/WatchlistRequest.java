package com.regulatrack.dto;

import com.regulatrack.enums.WatchlistType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for adding a flagged PAN or Account to the surveillance watchlist.
 */
public class WatchlistRequest {

    @NotNull(message = "Watchlist type is required (PAN or ACCOUNT_NUMBER)")
    private WatchlistType type;

    @NotBlank(message = "Value cannot be blank")
    private String value;

    @NotBlank(message = "Reason for watchlist inclusion is required")
    private String reason;

    public WatchlistRequest() {
    }

    public WatchlistRequest(WatchlistType type, String value, String reason) {
        this.type = type;
        this.value = value;
        this.reason = reason;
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
        this.value = value != null ? value.trim().toUpperCase() : null;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
