package com.lamp.log.service;

import com.lamp.log.dto.SavedSearchDto;
import com.lamp.log.model.SavedSearch;
import com.lamp.log.repository.SavedSearchRepository;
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
public class SavedSearchService {

    private final SavedSearchRepository savedSearchRepository;

    public List<SavedSearchDto> getSavedSearches(UUID userId, String source) {
        List<SavedSearch> searches;
        if (source != null) {
            searches = savedSearchRepository.findBySourceAndCreatedByOrSourceAndIsPublicTrue(source, userId, source);
        } else {
            searches = savedSearchRepository.findByCreatedByOrIsPublicTrueOrderByIsPinnedDescUseCountDesc(userId);
        }
        return searches.stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<SavedSearchDto> getById(UUID id) {
        return savedSearchRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public SavedSearchDto create(SavedSearchDto dto, UUID userId) {
        SavedSearch search = SavedSearch.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .source(dto.getSource())
                .query(dto.getQuery())
                .filters(dto.getFilters())
                .columns(dto.getColumns())
                .timeRange(dto.getTimeRange())
                .isPublic(dto.isPublic())
                .isPinned(dto.isPinned())
                .createdBy(userId)
                .build();

        SavedSearch saved = savedSearchRepository.save(search);
        log.info("Created saved search: {} for user: {}", saved.getId(), userId);
        return toDto(saved);
    }

    @Transactional
    public Optional<SavedSearchDto> update(UUID id, SavedSearchDto dto, UUID userId) {
        return savedSearchRepository.findById(id)
                .filter(search -> search.getCreatedBy().equals(userId))
                .map(search -> {
                    search.setName(dto.getName());
                    search.setDescription(dto.getDescription());
                    search.setQuery(dto.getQuery());
                    search.setFilters(dto.getFilters());
                    search.setColumns(dto.getColumns());
                    search.setTimeRange(dto.getTimeRange());
                    search.setPublic(dto.isPublic());
                    search.setPinned(dto.isPinned());
                    return toDto(savedSearchRepository.save(search));
                });
    }

    @Transactional
    public boolean delete(UUID id, UUID userId) {
        return savedSearchRepository.findById(id)
                .filter(search -> search.getCreatedBy().equals(userId))
                .map(search -> {
                    savedSearchRepository.delete(search);
                    log.info("Deleted saved search: {} by user: {}", id, userId);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public void incrementUseCount(UUID id) {
        savedSearchRepository.incrementUseCount(id);
    }

    private SavedSearchDto toDto(SavedSearch entity) {
        return SavedSearchDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .source(entity.getSource())
                .query(entity.getQuery())
                .filters(entity.getFilters())
                .columns(entity.getColumns())
                .timeRange(entity.getTimeRange())
                .isPublic(entity.isPublic())
                .isPinned(entity.isPinned())
                .useCount(entity.getUseCount())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
