package com.demo.integration.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "po_log")
@Data
public class PoLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long trackingId;

  private String poCode;

  @Column(nullable = false)
  private String state; // PoState enum name

  @Lob
  private String message;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();
}
