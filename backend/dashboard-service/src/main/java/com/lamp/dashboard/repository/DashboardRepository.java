package com.lamp.dashboard.repository;

import com.lamp.dashboard.model.Dashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DashboardRepository extends JpaRepository<Dashboard, UUID> {

    Optional<Dashboard> findBySlug(String slug);

    List<Dashboard> findByCreatedByOrderByUpdatedAtDesc(UUID userId);

    List<Dashboard> findByCreatedByOrIsPublicTrueOrderByUpdatedAtDesc(UUID userId);

    List<Dashboard> findByIsPublicTrueOrderByUpdatedAtDesc();

    List<Dashboard> findByFolderIdOrderByNameAsc(UUID folderId);

    @Query("SELECT d FROM Dashboard d WHERE d.createdBy = :userId OR d.isPublic = true ORDER BY d.isStarred DESC, d.updatedAt DESC")
    List<Dashboard> findAccessibleDashboards(UUID userId);

    @Query("SELECT d FROM Dashboard d WHERE (d.createdBy = :userId OR d.isPublic = true) AND LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Dashboard> searchDashboards(UUID userId, String search);

    boolean existsBySlug(String slug);
}
