package com.demo.integration.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductionOrderSubDto {
  @NotBlank
  private String order_number;

  @NotBlank
  private String site_code;

  private String mrp_controller;
  private String line_code;

  @Valid
  private List<OperationSubDto> operations = new ArrayList<>();

  private Boolean isSAP = true;
  private Boolean isSkipInterval = false;
}
