
Mini Production Order Integration Demo
======================================

Services:
- integration-service (REST + JMS Consumers/Producers)
- master-service (JMS Consumers/Producers)
- execution-service (JMS Consumers/Producers)

Broker:
- Apache ActiveMQ Artemis (single broker)

How to run (quick):
1) Start Artemis (see docker-compose.yml)
2) Run each Spring Boot service
3) POST to integration-service:
   POST http://localhost:8080/production-orders?isSkipInterval=true
