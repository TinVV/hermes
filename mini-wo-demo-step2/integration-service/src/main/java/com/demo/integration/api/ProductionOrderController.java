package com.demo.integration.api;

import com.demo.integration.consumer.ProductionOrderConsumer;
import com.demo.integration.domain.PoState;
import com.demo.integration.dto.ProductionOrderSubDto;
import com.demo.integration.dto.TrackingResponse;
import com.demo.integration.repo.PoLogRepository;
import com.demo.integration.repo.TrackingRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/production-orders")
@RequiredArgsConstructor
public class ProductionOrderController {

  private final ObjectMapper objectMapper;
  private final ProductionOrderConsumer consumer;
  private final TrackingRepository trackingRepository;
  private final PoLogRepository poLogRepository;

  /**
   * Mimic your current style: receive raw JSON string in body, then ObjectMapper.readValue(...)
   */
  @PostMapping
  public TrackingResponse create(@RequestBody String message,
                                 @RequestParam(defaultValue = "true") Boolean isSAP,
                                 @RequestParam(defaultValue = "false") Boolean isSkipInterval) throws Exception {

    ProductionOrderSubDto dto = objectMapper.readValue(message, ProductionOrderSubDto.class);
    dto.setIsSAP(isSAP);
    dto.setIsSkipInterval(isSkipInterval);

    Long trackingId = consumer.receiveMessage(dto);

    var tracking = trackingRepository.findById(trackingId).orElseThrow();
    var logs = poLogRepository.findByTrackingIdOrderByCreatedAtAsc(trackingId);
    String lastState = logs.isEmpty() ? PoState.EXECUTION_RECEIVED.name() : logs.get(logs.size()-1).getState();

    return new TrackingResponse(trackingId, tracking.getStatus(), lastState, "Check /h2-console or GET /tracking/" + trackingId);
  }

  @GetMapping("/tracking/{id}")
  public Object getTracking(@PathVariable Long id) {
    return trackingRepository.findById(id).orElseThrow();
  }

  @GetMapping("/tracking/{id}/logs")
  public Object getLogs(@PathVariable Long id) {
    return poLogRepository.findByTrackingIdOrderByCreatedAtAsc(id);
  }
}
