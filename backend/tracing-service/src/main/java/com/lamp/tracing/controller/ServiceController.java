package com.lamp.tracing.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.tracing.dto.ServiceDto;
import com.lamp.tracing.dto.ServiceOperationDto;
import com.lamp.tracing.service.ServiceRegistryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceRegistryService serviceRegistryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceDto>>> getAllServices(
            @RequestParam(required = false) String team) {
        List<ServiceDto> services;
        if (team != null && !team.isEmpty()) {
            services = serviceRegistryService.getServicesByTeam(team);
        } else {
            services = serviceRegistryService.getAllServices();
        }
        return ResponseEntity.ok(ApiResponse.success(services));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceDto>> getService(@PathVariable UUID id) {
        ServiceDto service = serviceRegistryService.getService(id);
        if (service == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ApiResponse.success(service));
    }

    @GetMapping("/{id}/operations")
    public ResponseEntity<ApiResponse<List<ServiceOperationDto>>> getServiceOperations(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(serviceRegistryService.getServiceOperations(id)));
    }

    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<String>> syncServices() {
        serviceRegistryService.syncServicesFromJaeger();
        return ResponseEntity.ok(ApiResponse.success("Services synced from Jaeger"));
    }
}
