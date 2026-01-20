package com.demo.integration.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tracking")
@Data
public class Tracking {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String type; // e.g. PRODUCTION_ORDER

  @Column(nullable = false)
  private String status; // TrackingStatus enum name

  @Lob
  @Column(nullable = false)
  private String data; // raw or transformed JSON

  private String description;

  private Long siteId;
  private String lineCode;
  private String workstationCodes;
  private String operationCodes;
}
