package com.demo.integration.service;

import org.springframework.stereotype.Service;

@Service
public class FakeSiteService {
  /**
   * Demo rule:
   * - site_code == "BAD" => invalid site (-1)
   * - otherwise => returns 100L
   */
  public Long getSiteId(String siteCode) {
    if (siteCode == null) return -1L;
    if ("BAD".equalsIgnoreCase(siteCode.trim())) return -1L;
    return 100L;
  }

  /**
   * Demo rule:
   * - if isSAP and siteId==100 and you want to simulate mode OFF => set siteCode "SAP_OFF"
   * - if !isSAP (Oracle) simulate OFF => siteCode "ORA_OFF"
   */
  public boolean isIntegrationModeOff(Long siteId, boolean isSAP, String siteCode) {
    if (siteId == null || siteId == -1L) return true;
    if (siteCode == null) return false;
    if (isSAP) return "SAP_OFF".equalsIgnoreCase(siteCode.trim());
    return "ORA_OFF".equalsIgnoreCase(siteCode.trim());
  }
}
