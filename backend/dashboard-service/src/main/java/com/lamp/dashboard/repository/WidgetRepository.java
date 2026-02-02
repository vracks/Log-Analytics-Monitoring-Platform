package com.lamp.dashboard.repository;

import com.lamp.dashboard.model.Widget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WidgetRepository extends JpaRepository<Widget, UUID> {

    List<Widget> findByDashboardIdOrderByCreatedAtAsc(UUID dashboardId);

    void deleteByDashboardId(UUID dashboardId);

    int countByDashboardId(UUID dashboardId);
}
