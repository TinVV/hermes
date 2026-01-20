package com.demo.integration.dto;

import lombok.Data;

@Data
public class CreatePoRequest {
  // raw JSON string (to mimic your current controller)
  private String message;
}
