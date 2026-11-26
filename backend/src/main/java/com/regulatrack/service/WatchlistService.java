package com.regulatrack.service;

import com.regulatrack.dto.WatchlistRequest;
import com.regulatrack.dto.WatchlistResponse;
import com.regulatrack.entity.Watchlist;
import com.regulatrack.exception.BadRequestException;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.WatchlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing high-scrutiny surveillance watchlist entries (PAN and Account numbers).
 */
@Service
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final AuditService auditService;

    public WatchlistService(WatchlistRepository watchlistRepository, AuditService auditService) {
        this.watchlistRepository = watchlistRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<WatchlistResponse> getAllWatchlist() {
        return watchlistRepository.findAll()
                .stream()
                .map(WatchlistResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public WatchlistResponse addToWatchlist(WatchlistRequest request, String adminUsername) {
        String cleanValue = request.getValue().trim().toUpperCase();
        if (watchlistRepository.existsByValue(cleanValue)) {
            throw new BadRequestException("Watchlist entry already exists for value: " + cleanValue);
        }

        Watchlist entry = new Watchlist(request.getType(), cleanValue, request.getReason(), adminUsername);
        Watchlist saved = watchlistRepository.save(entry);

        auditService.logAction(
                adminUsername,
                "ADD_WATCHLIST",
                String.format("Added %s (%s) to watchlist: %s", saved.getValue(), saved.getType(), saved.getReason())
        );

        return new WatchlistResponse(saved);
    }

    @Transactional
    public void removeFromWatchlist(Long id, String adminUsername) {
        Watchlist entry = watchlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Watchlist entry not found with id: " + id));

        watchlistRepository.delete(entry);

        auditService.logAction(
                adminUsername,
                "REMOVE_WATCHLIST",
                String.format("Removed %s (%s) from watchlist", entry.getValue(), entry.getType())
        );
    }
}
