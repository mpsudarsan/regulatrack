package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.WatchlistRequest;
import com.regulatrack.dto.WatchlistResponse;
import com.regulatrack.service.WatchlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Admin managing high-scrutiny surveillance watchlist entries.
 */
@RestController
@RequestMapping("/api/watchlist")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Watchlist (Admin)", description = "Manage flagged PANs and account numbers under high scrutiny")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    @Operation(summary = "List all surveillance watchlist entries")
    public ResponseEntity<ApiResponse<List<WatchlistResponse>>> getWatchlist() {
        List<WatchlistResponse> list = watchlistService.getAllWatchlist();
        return ResponseEntity.ok(ApiResponse.success(list, "Watchlist retrieved successfully"));
    }

    @PostMapping
    @Operation(summary = "Add a flagged PAN or Account number to the watchlist")
    public ResponseEntity<ApiResponse<WatchlistResponse>> addToWatchlist(
            @Valid @RequestBody WatchlistRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String adminUser = currentUser != null ? currentUser.getUsername() : "admin";
        WatchlistResponse created = watchlistService.addToWatchlist(request, adminUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Watchlist entry created successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove an entry from the watchlist")
    public ResponseEntity<ApiResponse<Void>> removeFromWatchlist(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        String adminUser = currentUser != null ? currentUser.getUsername() : "admin";
        watchlistService.removeFromWatchlist(id, adminUser);
        return ResponseEntity.ok(ApiResponse.success(null, "Watchlist entry removed successfully"));
    }
}
