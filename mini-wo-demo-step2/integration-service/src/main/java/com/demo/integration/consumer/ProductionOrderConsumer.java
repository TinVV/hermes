package com.demo.integration.consumer;

import com.demo.integration.domain.PoState;
import com.demo.integration.dto.ProductionOrderSubDto;
import com.demo.integration.service.FakeSiteService;
import com.demo.integration.service.TrackingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductionOrderConsumer {

  private final TrackingService trackingService;
  private final FakeSiteService fakeSiteService;
  private final ObjectMapper objectMapper;

  @Transactional(rollbackFor = Exception.class)
  public Long receiveMessage(ProductionOrderSubDto dto) throws Exception {
    // 1) Tracking RECEIVED
    var tracking = trackingService.createReceived(dto);
    Long trackingId = tracking.getId();

    try {
      log.info("[INBOUND] Start collect PO, trackingId={}", trackingId);

      // 2) transform (tối giản để bạn quen pattern)
      normalize(dto);
      trackingService.updateData(trackingId, dto);

      // 3) validate site
      Long siteId = fakeSiteService.getSiteId(dto.getSite_code());
      if (siteId.equals(-1L)) {
        trackingService.markError(trackingId, "INVALID_SITE");
        trackingService.savePoLog(trackingId, dto.getOrder_number(), PoState.EXECUTION_ERROR, "INVALID_SITE");
        return trackingId;
      }

      // 4) check integration mode (demo)
      boolean modeOff = fakeSiteService.isIntegrationModeOff(siteId, Boolean.TRUE.equals(dto.getIsSAP()), dto.getSite_code());
      if (modeOff) {
        trackingService.markError(trackingId, "INCOMPATIBLE_ERP_CONNECTION");
        trackingService.savePoLog(trackingId, dto.getOrder_number(), PoState.EXECUTION_ERROR, "INCOMPATIBLE_ERP_CONNECTION");
        return trackingId;
      }

      // 5) set codes into tracking
      trackingService.updateCodes(trackingId, dto, siteId);

      // 6) Save PO log state at integration side
      if (Boolean.TRUE.equals(dto.getIsSkipInterval())) {
        trackingService.markProcessing(trackingId);
        trackingService.savePoLog(trackingId, dto.getOrder_number(), PoState.EXECUTION_PROCESSING, "COLLECTED_OK_SKIP_INTERVAL");
      } else {
        trackingService.savePoLog(trackingId, dto.getOrder_number(), PoState.EXECUTION_RECEIVED, "COLLECTED_OK_WAIT_INTERVAL");
      }

      return trackingId;
    } catch (Exception e) {
      trackingService.markError(trackingId, e.getMessage());
      trackingService.savePoLog(trackingId, dto.getOrder_number(), PoState.EXECUTION_ERROR, e.getMessage());
      throw e;
    }
  }

  private void normalize(ProductionOrderSubDto dto) {
    if (dto.getLine_code() != null) dto.setLine_code(dto.getLine_code().trim());
    if (dto.getMrp_controller() != null) dto.setMrp_controller(dto.getMrp_controller().trim());
  }
}
