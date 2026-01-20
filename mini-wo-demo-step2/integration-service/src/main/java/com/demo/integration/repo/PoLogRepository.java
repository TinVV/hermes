package com.demo.integration.repo;

import com.demo.integration.domain.PoLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PoLogRepository extends JpaRepository<PoLog, Long> {
  List<PoLog> findByTrackingIdOrderByCreatedAtAsc(Long trackingId);
}
