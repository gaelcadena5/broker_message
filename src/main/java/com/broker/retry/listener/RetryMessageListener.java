package com.broker.retry.listener;

import com.broker.retry.domain.entity.OrderRetryJob;
import com.broker.retry.domain.entity.PaymentRetryJob;
import com.broker.retry.domain.entity.ProductRetryJob;
import com.broker.retry.domain.entity.RetryPayload;
import com.broker.retry.domain.entity.RetryStatus;
import com.broker.retry.service.JobPersistenceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetryMessageListener {

    private final JobPersistenceService jobPersistenceService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "payments_retry_jobs", groupId = "broker-retry-group")
    public void consumePaymentRetry(String message) {
        log.info("Received message on payments_retry_jobs: {}", message);
        try {
            PaymentRetryJob job = new PaymentRetryJob();
            job.setPayload(parsePayload(message));
            job.setStatus(RetryStatus.PENDING);
            jobPersistenceService.save(job);
        } catch (Exception e) {
            log.error("Error processing payment retry message: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "order_retry_jobs", groupId = "broker-retry-group")
    public void consumeOrderRetry(String message) {
        log.info("Received message on order_retry_jobs: {}", message);
        try {
            OrderRetryJob job = new OrderRetryJob();
            job.setPayload(parsePayload(message));
            job.setStatus(RetryStatus.PENDING);
            jobPersistenceService.save(job);
        } catch (Exception e) {
            log.error("Error processing order retry message: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "product_retry_jobs", groupId = "broker-retry-group")
    public void consumeProductRetry(String message) {
        log.info("Received message on product_retry_jobs: {}", message);
        try {
            ProductRetryJob job = new ProductRetryJob();
            job.setPayload(parsePayload(message));
            job.setStatus(RetryStatus.PENDING);
            jobPersistenceService.save(job);
        } catch (Exception e) {
            log.error("Error processing product retry message: {}", e.getMessage());
        }
    }

    private RetryPayload parsePayload(String message) throws Exception {
        return objectMapper.readValue(message, RetryPayload.class);
    }
}
