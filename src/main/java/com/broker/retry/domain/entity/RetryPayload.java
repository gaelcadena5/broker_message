package com.broker.retry.domain.entity;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RetryPayload {
    private JsonNode data;
    private StepStatus sendEmail;
    private StepStatus updateRetryJobs;
    private StepStatus updateMongoDb;

    public RetryPayload() {
        this.sendEmail = new StepStatus();
        this.updateRetryJobs = new StepStatus();
        this.updateMongoDb = new StepStatus();
    }
}
