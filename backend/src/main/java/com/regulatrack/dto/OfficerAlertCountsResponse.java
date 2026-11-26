package com.regulatrack.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Summary counts and active countdown alerts for Compliance Officer dashboard.
 */
public class OfficerAlertCountsResponse {

    private long myOpen;
    private long dueSoon;
    private long expired;
    private long escalated;
    private long cleared;
    private List<ActiveAlertSummaryResponse> myActiveAlerts = new ArrayList<>();
    private LocalDateTime serverTime;

    public OfficerAlertCountsResponse() {
    }

    public OfficerAlertCountsResponse(long myOpen, long dueSoon, long expired, long escalated, long cleared) {
        this.myOpen = myOpen;
        this.dueSoon = dueSoon;
        this.expired = expired;
        this.escalated = escalated;
        this.cleared = cleared;
        this.serverTime = LocalDateTime.now();
    }

    public long getMyOpen() {
        return myOpen;
    }

    public void setMyOpen(long myOpen) {
        this.myOpen = myOpen;
    }

    public long getDueSoon() {
        return dueSoon;
    }

    public void setDueSoon(long dueSoon) {
        this.dueSoon = dueSoon;
    }

    public long getExpired() {
        return expired;
    }

    public void setExpired(long expired) {
        this.expired = expired;
    }

    public long getEscalated() {
        return escalated;
    }

    public void setEscalated(long escalated) {
        this.escalated = escalated;
    }

    public long getCleared() {
        return cleared;
    }

    public void setCleared(long cleared) {
        this.cleared = cleared;
    }

    public List<ActiveAlertSummaryResponse> getMyActiveAlerts() {
        return myActiveAlerts;
    }

    public void setMyActiveAlerts(List<ActiveAlertSummaryResponse> myActiveAlerts) {
        this.myActiveAlerts = myActiveAlerts;
    }

    public LocalDateTime getServerTime() {
        return serverTime;
    }

    public void setServerTime(LocalDateTime serverTime) {
        this.serverTime = serverTime;
    }
}
