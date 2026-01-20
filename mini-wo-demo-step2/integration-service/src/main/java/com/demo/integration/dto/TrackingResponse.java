package com.demo.integration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TrackingResponse {
  private Long trackingId;
  private String trackingStatus;
  private String poState;
  private String note;
}
