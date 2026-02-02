package com.lamp.log.repository;

import com.lamp.log.model.SavedSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SavedSearchRepository extends JpaRepository<SavedSearch, UUID> {

    List<SavedSearch> findByCreatedByOrIsPublicTrueOrderByIsPinnedDescUseCountDesc(UUID userId);

    List<SavedSearch> findByCreatedByOrderByCreatedAtDesc(UUID userId);

    List<SavedSearch> findBySourceAndCreatedByOrSourceAndIsPublicTrue(String source1, UUID userId, String source2);

    @Modifying
    @Query("UPDATE SavedSearch s SET s.useCount = s.useCount + 1 WHERE s.id = :id")
    void incrementUseCount(UUID id);
}
