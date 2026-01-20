package com.demo.integration.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationSubDto {
  @NotBlank
  private String work_station_code;

  @NotBlank
  private String operation_code;
}
