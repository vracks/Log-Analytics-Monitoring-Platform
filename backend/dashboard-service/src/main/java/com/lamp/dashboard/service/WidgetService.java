package com.lamp.dashboard.service;

import com.lamp.dashboard.dto.WidgetCreateRequest;
import com.lamp.dashboard.dto.WidgetDto;
import com.lamp.dashboard.dto.WidgetUpdateRequest;
import com.lamp.dashboard.model.Dashboard;
import com.lamp.dashboard.model.Widget;
import com.lamp.dashboard.repository.DashboardRepository;
import com.lamp.dashboard.repository.WidgetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WidgetService {

    private final WidgetRepository widgetRepository;
    private final DashboardRepository dashboardRepository;

    public List<WidgetDto> getWidgetsByDashboard(UUID dashboardId) {
        return widgetRepository.findByDashboardIdOrderByCreatedAtAsc(dashboardId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<WidgetDto> getById(UUID id) {
        return widgetRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public Optional<WidgetDto> create(WidgetCreateRequest request) {
        return dashboardRepository.findById(request.getDashboardId())
                .map(dashboard -> {
                    Widget widget = Widget.builder()
                            .dashboard(dashboard)
                            .type(request.getType())
                            .title(request.getTitle())
                            .description(request.getDescription())
                            .config(request.getConfig())
                            .position(request.getPosition())
                            .dataSource(request.getDataSource())
                            .query(request.getQuery())
                            .build();

                    Widget saved = widgetRepository.save(widget);
                    log.info("Created widget: {} for dashboard: {}", saved.getId(), dashboard.getId());
                    return toDto(saved);
                });
    }

    @Transactional
    public Optional<WidgetDto> update(UUID id, WidgetUpdateRequest request) {
        return widgetRepository.findById(id)
                .map(widget -> {
                    if (request.getType() != null) {
                        widget.setType(request.getType());
                    }
                    if (request.getTitle() != null) {
                        widget.setTitle(request.getTitle());
                    }
                    if (request.getDescription() != null) {
                        widget.setDescription(request.getDescription());
                    }
                    if (request.getConfig() != null) {
                        widget.setConfig(request.getConfig());
                    }
                    if (request.getPosition() != null) {
                        widget.setPosition(request.getPosition());
                    }
                    if (request.getDataSource() != null) {
                        widget.setDataSource(request.getDataSource());
                    }
                    if (request.getQuery() != null) {
                        widget.setQuery(request.getQuery());
                    }

                    Widget saved = widgetRepository.save(widget);
                    log.info("Updated widget: {}", id);
                    return toDto(saved);
                });
    }

    @Transactional
    public boolean delete(UUID id) {
        return widgetRepository.findById(id)
                .map(widget -> {
                    widgetRepository.delete(widget);
                    log.info("Deleted widget: {}", id);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public void deleteAllByDashboard(UUID dashboardId) {
        widgetRepository.deleteByDashboardId(dashboardId);
        log.info("Deleted all widgets for dashboard: {}", dashboardId);
    }

    private WidgetDto toDto(Widget entity) {
        return WidgetDto.builder()
                .id(entity.getId())
                .dashboardId(entity.getDashboard().getId())
                .type(entity.getType())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .config(entity.getConfig())
                .position(entity.getPosition())
                .dataSource(entity.getDataSource())
                .query(entity.getQuery())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
