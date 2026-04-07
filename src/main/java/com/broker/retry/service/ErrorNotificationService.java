package com.broker.retry.service;

import com.broker.retry.domain.entity.BaseRetryJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ErrorNotificationService {
    
    public void sendErrorEmail(BaseRetryJob job, String errorDetail) {
        // Implementation for sending an email (via SMTP or simulated)
        log.error("Sending ERROR Email for Job ID {} Type {}: {}", job.getId(), job.getClass().getSimpleName(), errorDetail);
    }
}
