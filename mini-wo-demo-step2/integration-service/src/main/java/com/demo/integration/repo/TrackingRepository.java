package com.demo.integration.repo;

import com.demo.integration.domain.Tracking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackingRepository extends JpaRepository<Tracking, Long> {}
