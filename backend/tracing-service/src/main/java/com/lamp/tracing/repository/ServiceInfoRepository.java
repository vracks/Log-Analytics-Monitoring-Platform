package com.lamp.tracing.repository;

import com.lamp.tracing.model.ServiceInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServiceInfoRepository extends JpaRepository<ServiceInfo, UUID> {

    Optional<ServiceInfo> findByName(String name);

    List<ServiceInfo> findAllByOrderByNameAsc();

    List<ServiceInfo> findByTeamOrderByNameAsc(String team);
}
