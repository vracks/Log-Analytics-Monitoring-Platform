package com.lamp.dashboard.service;

import com.lamp.dashboard.dto.*;
import com.lamp.dashboard.model.Dashboard;
import com.lamp.dashboard.repository.DashboardRepository;
import com.lamp.dashboard.repository.WidgetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final WidgetRepository widgetRepository;

    public List<DashboardDto> getDashboards(UUID userId, String search) {
        List<Dashboard> dashboards;
        if (search != null && !search.isBlank()) {
            dashboards = dashboardRepository.searchDashboards(userId, search);
        } else if (userId != null) {
            dashboards = dashboardRepository.findAccessibleDashboards(userId);
        } else {
            dashboards = dashboardRepository.findByIsPublicTrueOrderByUpdatedAtDesc();
        }
        return dashboards.stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<DashboardDto> getById(UUID id) {
        return dashboardRepository.findById(id).map(this::toDtoWithWidgets);
    }

    public Optional<DashboardDto> getBySlug(String slug) {
        return dashboardRepository.findBySlug(slug).map(this::toDtoWithWidgets);
    }

    @Transactional
    public DashboardDto create(DashboardCreateRequest request, UUID userId) {
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = generateSlug(request.getName());
        }

        // Ensure slug is unique
        if (dashboardRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        Dashboard dashboard = Dashboard.builder()
                .name(request.getName())
                .description(request.getDescription())
                .slug(slug)
                .layout(request.getLayout() != null ? request.getLayout() : new ArrayList<>())
                .variables(request.getVariables() != null ? request.getVariables() : new ArrayList<>())
                .timeRange(request.getTimeRange() != null ? request.getTimeRange() : Map.of("from", "now-1h", "to", "now"))
                .refreshInterval(request.getRefreshInterval())
                .tags(request.getTags() != null ? request.getTags() : new String[0])
                .isPublic(request.isPublic())
                .folderId(request.getFolderId())
                .createdBy(userId)
                .version(1)
                .build();

        Dashboard saved = dashboardRepository.save(dashboard);
        log.info("Created dashboard: {} for user: {}", saved.getId(), userId);
        return toDto(saved);
    }

    @Transactional
    public Optional<DashboardDto> update(UUID id, DashboardUpdateRequest request, UUID userId) {
        return dashboardRepository.findById(id)
                .map(dashboard -> {
                    if (request.getName() != null) {
                        dashboard.setName(request.getName());
                    }
                    if (request.getDescription() != null) {
                        dashboard.setDescription(request.getDescription());
                    }
                    if (request.getSlug() != null && !request.getSlug().equals(dashboard.getSlug())) {
                        String newSlug = request.getSlug();
                        if (dashboardRepository.existsBySlug(newSlug)) {
                            newSlug = newSlug + "-" + UUID.randomUUID().toString().substring(0, 8);
                        }
                        dashboard.setSlug(newSlug);
                    }
                    if (request.getLayout() != null) {
                        dashboard.setLayout(request.getLayout());
                    }
                    if (request.getVariables() != null) {
                        dashboard.setVariables(request.getVariables());
                    }
                    if (request.getTimeRange() != null) {
                        dashboard.setTimeRange(request.getTimeRange());
                    }
                    if (request.getRefreshInterval() != null) {
                        dashboard.setRefreshInterval(request.getRefreshInterval());
                    }
                    if (request.getTags() != null) {
                        dashboard.setTags(request.getTags());
                    }
                    if (request.getIsPublic() != null) {
                        dashboard.setPublic(request.getIsPublic());
                    }
                    if (request.getIsStarred() != null) {
                        dashboard.setStarred(request.getIsStarred());
                    }
                    if (request.getFolderId() != null) {
                        dashboard.setFolderId(request.getFolderId());
                    }

                    dashboard.setVersion(dashboard.getVersion() + 1);
                    Dashboard saved = dashboardRepository.save(dashboard);
                    log.info("Updated dashboard: {} by user: {}", id, userId);
                    return toDto(saved);
                });
    }

    @Transactional
    public boolean delete(UUID id, UUID userId) {
        return dashboardRepository.findById(id)
                .map(dashboard -> {
                    dashboardRepository.delete(dashboard);
                    log.info("Deleted dashboard: {} by user: {}", id, userId);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<DashboardDto> toggleStar(UUID id, UUID userId) {
        return dashboardRepository.findById(id)
                .map(dashboard -> {
                    dashboard.setStarred(!dashboard.isStarred());
                    Dashboard saved = dashboardRepository.save(dashboard);
                    log.info("Toggled star for dashboard: {} to {} by user: {}", id, saved.isStarred(), userId);
                    return toDto(saved);
                });
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    private DashboardDto toDto(Dashboard entity) {
        return DashboardDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .slug(entity.getSlug())
                .layout(entity.getLayout())
                .variables(entity.getVariables())
                .timeRange(entity.getTimeRange())
                .refreshInterval(entity.getRefreshInterval())
                .tags(entity.getTags())
                .isPublic(entity.isPublic())
                .isStarred(entity.isStarred())
                .version(entity.getVersion())
                .folderId(entity.getFolderId())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .widgetCount(widgetRepository.countByDashboardId(entity.getId()))
                .build();
    }

    private DashboardDto toDtoWithWidgets(Dashboard entity) {
        DashboardDto dto = toDto(entity);
        dto.setWidgets(entity.getWidgets().stream()
                .map(widget -> WidgetDto.builder()
                        .id(widget.getId())
                        .dashboardId(entity.getId())
                        .type(widget.getType())
                        .title(widget.getTitle())
                        .description(widget.getDescription())
                        .config(widget.getConfig())
                        .position(widget.getPosition())
                        .dataSource(widget.getDataSource())
                        .query(widget.getQuery())
                        .createdAt(widget.getCreatedAt())
                        .updatedAt(widget.getUpdatedAt())
                        .build())
                .collect(Collectors.toList()));
        return dto;
    }
}
