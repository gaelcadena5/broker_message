package com.broker.retry.chain;

import com.broker.retry.domain.entity.RetryStatus;
import com.broker.retry.service.ErrorNotificationService;
import com.broker.retry.service.JobPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public abstract class RetryHandler {
    protected RetryHandler next;
    protected final JobPersistenceService jobPersistenceService;
    protected final ErrorNotificationService errorNotificationService;

    public void setNext(RetryHandler next) {
        this.next = next;
    }

    public void handle(RetryContext context) {
        try {
            process(context);
            if (next != null) {
                next.handle(context);
            }
        } catch (Exception e) {
            log.error("Error processing retry job: {}", e.getMessage(), e);
            handleError(context, e);
        }
    }

    protected abstract void process(RetryContext context);

    protected void handleError(RetryContext context, Exception e) {
        context.getJob().setStatus(RetryStatus.FAILED);
        context.getJob().setErrorMessage(getStepName() + " failed: " + e.getMessage());
        
        if (context.getJob().getPayload() != null) {
            String step = getStepName();
            if ("SEND_EMAIL_STEP".equals(step)) {
                context.getJob().getPayload().getSendEmail().setStatus("FAILED");
                context.getJob().getPayload().getSendEmail().setMessage(e.getMessage());
            } else if ("UPDATE_DB_STEP".equals(step)) {
                context.getJob().getPayload().getUpdateRetryJobs().setStatus("FAILED");
                context.getJob().getPayload().getUpdateRetryJobs().setMessage(e.getMessage());
            } else if ("UPDATE_MONGO_STEP".equals(step)) {
                context.getJob().getPayload().getUpdateMongoDb().setStatus("FAILED");
                context.getJob().getPayload().getUpdateMongoDb().setMessage(e.getMessage());
            }
        }
        
        jobPersistenceService.save(context.getJob());
        errorNotificationService.sendErrorEmail(context.getJob(), e.getMessage());
    }

    protected abstract String getStepName();
}
