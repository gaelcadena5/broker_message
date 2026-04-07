package com.broker.retry.chain.steps;

import com.broker.retry.chain.RetryContext;
import com.broker.retry.chain.RetryHandler;
import com.broker.retry.domain.entity.RetryPayload;
import com.broker.retry.domain.entity.RetryStatus;
import com.broker.retry.service.ErrorNotificationService;
import com.broker.retry.service.JobPersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UpdateDbHandler extends RetryHandler {

    public UpdateDbHandler(JobPersistenceService jobPersistenceService, 
                           ErrorNotificationService errorNotificationService) {
        super(jobPersistenceService, errorNotificationService);
    }

    @Override
    protected void process(RetryContext context) {
        log.info("Executing Step C: Update DB to SUCCESS for Job {}", context.getJob().getId());
        try {
            context.getJob().setStatus(RetryStatus.SUCCESS);
            
            RetryPayload payload = context.getJob().getPayload();
            if (payload != null) {
                payload.getUpdateRetryJobs().setStatus("SUCCESS");
                payload.getUpdateRetryJobs().setMessage("Registro actualizado correctamente");
            }
            
            jobPersistenceService.save(context.getJob());
            log.info("Job {} updated to SUCCESS", context.getJob().getId());
        } catch (Exception e) {
            throw new RuntimeException("DB update failed", e);
        }
    }

    @Override
    protected String getStepName() {
        return "UPDATE_DB_STEP";
    }
}
