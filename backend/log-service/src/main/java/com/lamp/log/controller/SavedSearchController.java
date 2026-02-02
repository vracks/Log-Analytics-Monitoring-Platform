package com.lamp.log.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.log.dto.SavedSearchDto;
import com.lamp.log.service.SavedSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/saved-searches")
@RequiredArgsConstructor
public class SavedSearchController {

    private final SavedSearchService savedSearchService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SavedSearchDto>>> getSavedSearches(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(required = false) String source) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : null;
        List<SavedSearchDto> searches = savedSearchService.getSavedSearches(userUuid, source);
        return ResponseEntity.ok(ApiResponse.success(searches));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SavedSearchDto>> getById(@PathVariable UUID id) {
        return savedSearchService.getById(id)
                .map(search -> ResponseEntity.ok(ApiResponse.success(search)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Default user ID for development when no auth is available
    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @PostMapping
    public ResponseEntity<ApiResponse<SavedSearchDto>> create(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody SavedSearchDto dto) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        SavedSearchDto created = savedSearchService.create(dto, userUuid);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SavedSearchDto>> update(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody SavedSearchDto dto) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return savedSearchService.update(id, dto, userUuid)
                .map(search -> ResponseEntity.ok(ApiResponse.success(search)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        if (savedSearchService.delete(id, userUuid)) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/use")
    public ResponseEntity<ApiResponse<Void>> incrementUseCount(@PathVariable UUID id) {
        savedSearchService.incrementUseCount(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
