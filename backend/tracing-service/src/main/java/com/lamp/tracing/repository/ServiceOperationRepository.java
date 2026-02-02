package com.lamp.tracing.repository;

import com.lamp.tracing.model.ServiceOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ServiceOperationRepository extends JpaRepository<ServiceOperation, UUID> {

    List<ServiceOperation> findByServiceIdOrderByNameAsc(UUID serviceId);
}
