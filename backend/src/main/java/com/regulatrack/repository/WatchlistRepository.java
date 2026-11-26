package com.regulatrack.repository;

import com.regulatrack.entity.Watchlist;
import com.regulatrack.enums.WatchlistType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA Repository for Watchlist entries (flagged PAN or accounts).
 */
@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    boolean existsByTypeAndValue(WatchlistType type, String value);
    boolean existsByValue(String value);
    Optional<Watchlist> findByValue(String value);
}
