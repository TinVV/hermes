package com.demo.integration.service;

import com.demo.integration.domain.PoLog;
import com.demo.integration.domain.PoState;
import com.demo.integration.domain.Tracking;
import com.demo.integration.domain.TrackingStatus;
import com.demo.integration.dto.ProductionOrderSubDto;
import com.demo.integration.repo.PoLogRepository;
import com.demo.integration.repo.TrackingRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrackingService {

  private final TrackingRepository trackingRepository;
  private final PoLogRepository poLogRepository;
  private final ObjectMapper objectMapper;

  @Transactional
  public Tracking createReceived(ProductionOrderSubDto dto) throws Exception {
    Tracking t = new Tracking();
    t.setType("PRODUCTION_ORDER");
    t.setStatus(TrackingStatus.RECEIVED.name());
    t.setData(objectMapper.writeValueAsString(dto));
    return trackingRepository.save(t);
  }

  @Transactional
  public Tracking updateData(Long trackingId, ProductionOrderSubDto dto) throws Exception {
    Tracking t = trackingRepository.findById(trackingId)
        .orElseThrow(() -> new IllegalArgumentException("Tracking not found: " + trackingId));
    t.setData(objectMapper.writeValueAsString(dto));
    return trackingRepository.save(t);
  }

  @Transactional
  public void updateCodes(Long trackingId, ProductionOrderSubDto dto, Long siteId) {
    Tracking t = trackingRepository.findById(trackingId)
        .orElseThrow(() -> new IllegalArgumentException("Tracking not found: " + trackingId));

    String ws = dto.getOperations().stream()
        .map(op -> op.getWork_station_code())
        .distinct()
        .collect(Collectors.joining(", "));
    String ops = dto.getOperations().stream()
        .map(op -> op.getOperation_code())
        .distinct()
        .collect(Collectors.joining(", "));

    t.setSiteId(siteId);
    t.setLineCode(dto.getLine_code());
    t.setWorkstationCodes(ws);
    t.setOperationCodes(ops);

    trackingRepository.save(t);
  }

  @Transactional
  public void markProcessing(Long trackingId) {
    patchStatus(trackingId, TrackingStatus.PROCESSING.name(), null);
  }

  @Transactional
  public void markSuccess(Long trackingId) {
    patchStatus(trackingId, TrackingStatus.SUCCESS.name(), null);
  }

  @Transactional
  public void markWarning(Long trackingId, String description) {
    patchStatus(trackingId, TrackingStatus.WARNING.name(), description);
  }

  @Transactional
  public void markError(Long trackingId, String description) {
    patchStatus(trackingId, TrackingStatus.ERROR.name(), description);
  }

  private void patchStatus(Long trackingId, String status, String description) {
    Tracking t = trackingRepository.findById(trackingId)
        .orElseThrow(() -> new IllegalArgumentException("Tracking not found: " + trackingId));
    t.setStatus(status);
    if (description != null) t.setDescription(description);
    trackingRepository.save(t);
  }

  @Transactional
  public void savePoLog(Long trackingId, String poCode, PoState state, String message) {
    PoLog log = new PoLog();
    log.setTrackingId(trackingId);
    log.setPoCode(poCode);
    log.setState(state.name());
    log.setMessage(message);
    poLogRepository.save(log);
  }
}
