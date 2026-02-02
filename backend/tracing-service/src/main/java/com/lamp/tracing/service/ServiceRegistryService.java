package com.lamp.tracing.service;

import com.lamp.tracing.dto.ServiceDto;
import com.lamp.tracing.dto.ServiceOperationDto;
import com.lamp.tracing.model.ServiceInfo;
import com.lamp.tracing.model.ServiceOperation;
import com.lamp.tracing.repository.ServiceInfoRepository;
import com.lamp.tracing.repository.ServiceOperationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceRegistryService {

    private final ServiceInfoRepository serviceInfoRepository;
    private final ServiceOperationRepository serviceOperationRepository;
    private final TraceQueryService traceQueryService;

    public List<ServiceDto> getAllServices() {
        return serviceInfoRepository.findAllByOrderByNameAsc().stream()
                .map(this::toDto)
                .toList();
    }

    public ServiceDto getService(UUID id) {
        return serviceInfoRepository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    public List<ServiceDto> getServicesByTeam(String team) {
        return serviceInfoRepository.findByTeamOrderByNameAsc(team).stream()
                .map(this::toDto)
                .toList();
    }

    public List<ServiceOperationDto> getServiceOperations(UUID serviceId) {
        return serviceOperationRepository.findByServiceIdOrderByNameAsc(serviceId).stream()
                .map(this::toOperationDto)
                .toList();
    }

    @Transactional
    public void syncServicesFromJaeger() {
        List<String> jaegerServices = traceQueryService.getServices();
        Instant now = Instant.now();

        for (String serviceName : jaegerServices) {
            ServiceInfo serviceInfo = serviceInfoRepository.findByName(serviceName)
                    .orElse(ServiceInfo.builder()
                            .name(serviceName)
                            .displayName(serviceName)
                            .firstSeenAt(now)
                            .lastSeenAt(now)
                            .build());

            serviceInfo.setLastSeenAt(now);
            ServiceInfo saved = serviceInfoRepository.save(serviceInfo);

            // Sync operations for this service
            List<String> operations = traceQueryService.getOperations(serviceName);
            for (String opName : operations) {
                List<ServiceOperation> existing = serviceOperationRepository
                        .findByServiceIdOrderByNameAsc(saved.getId());

                boolean found = existing.stream().anyMatch(op -> op.getName().equals(opName));
                if (!found) {
                    serviceOperationRepository.save(ServiceOperation.builder()
                            .serviceId(saved.getId())
                            .name(opName)
                            .firstSeenAt(now)
                            .lastSeenAt(now)
                            .build());
                } else {
                    existing.stream()
                            .filter(op -> op.getName().equals(opName))
                            .findFirst()
                            .ifPresent(op -> {
                                op.setLastSeenAt(now);
                                serviceOperationRepository.save(op);
                            });
                }
            }
        }

        log.info("Synced {} services from Jaeger", jaegerServices.size());
    }

    private ServiceDto toDto(ServiceInfo entity) {
        return ServiceDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .displayName(entity.getDisplayName())
                .description(entity.getDescription())
                .owner(entity.getOwner())
                .team(entity.getTeam())
                .tags(entity.getTags())
                .metadata(entity.getMetadata())
                .firstSeenAt(entity.getFirstSeenAt())
                .lastSeenAt(entity.getLastSeenAt())
                .build();
    }

    private ServiceOperationDto toOperationDto(ServiceOperation entity) {
        return ServiceOperationDto.builder()
                .id(entity.getId())
                .serviceId(entity.getServiceId())
                .name(entity.getName())
                .spanKind(entity.getSpanKind())
                .firstSeenAt(entity.getFirstSeenAt())
                .lastSeenAt(entity.getLastSeenAt())
                .build();
    }
}
