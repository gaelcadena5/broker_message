package com.broker.retry.chain.steps;

import com.broker.retry.chain.RetryContext;
import com.broker.retry.chain.RetryHandler;
import com.broker.retry.service.ErrorNotificationService;
import com.broker.retry.service.JobPersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class RestCallHandler extends RetryHandler {

    private final RestTemplate restTemplate;

    public RestCallHandler(JobPersistenceService jobPersistenceService, 
                           ErrorNotificationService errorNotificationService,
                           RestTemplate restTemplate) {
        super(jobPersistenceService, errorNotificationService);
        this.restTemplate = restTemplate;
    }

    @Override
    protected void process(RetryContext context) {
        log.info("Executing Step A: Rest Call to target URL {}", context.getTargetUrl());
        // Simulating the REST call using RestTemplate. 
        // In a real scenario, we might POST context.getJob().getPayload().getData()
        try {
            // restTemplate.postForObject(context.getTargetUrl(), context.getJob().getPayload().getData(), String.class);
            log.info("REST Call successful for Job {}", context.getJob().getId());
        } catch (Exception e) {
            throw new RuntimeException("REST call failed: " + e.getMessage(), e);
        }
    }

    @Override
    protected String getStepName() {
        return "REST_CALL_STEP";
    }
}
