Mini Production Order Integration Demo (Step 2)
==============================================

What you get in Step 2
- Integration service fully runnable (REST + Tracking + simple PO log) using H2 + Spring Data JPA.
- Master & Execution services are still skeleton (Step 3+ will add JMS flows).

Run Integration service
1) cd integration-service
2) mvn spring-boot:run
3) Open H2 console: http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:integrationdb
   User: sa
   Password: (empty)

Test API
POST http://localhost:8080/production-orders?isSAP=true&isSkipInterval=false
Body: raw JSON string (same shape as ProductionOrderSubDto, minimal fields)

Example body:
{
  "order_number": "PO-0001",
  "site_code": "HCM",
  "mrp_controller": "MC-01",
  "line_code": "LINE-A",
  "operations": [
    {"work_station_code": "WS-01", "operation_code": "OP-10"},
    {"work_station_code": "WS-02", "operation_code": "OP-20"}
  ]
}
