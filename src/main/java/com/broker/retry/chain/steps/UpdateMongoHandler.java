package com.broker.retry.chain.steps;

import com.broker.retry.chain.RetryContext;
import com.broker.retry.chain.RetryHandler;
import com.broker.retry.domain.document.MongoRetryJobDocument;
import com.broker.retry.domain.entity.RetryPayload;
import com.broker.retry.service.ErrorNotificationService;
import com.broker.retry.service.JobPersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class UpdateMongoHandler extends RetryHandler {

    private final MongoTemplate mongoTemplate;

    public UpdateMongoHandler(JobPersistenceService jobPersistenceService, 
                              ErrorNotificationService errorNotificationService,
                              MongoTemplate mongoTemplate) {
        super(jobPersistenceService, errorNotificationService);
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    protected void process(RetryContext context) {
        log.info("Executing Step D: Create MongoDB record for Job {}", context.getJob().getId());
        try {
            MongoRetryJobDocument document = new MongoRetryJobDocument();
            document.setPostgresJobId(context.getJob().getId());
            document.setJobType(context.getJob().getClass().getSimpleName());
            document.setPayload(context.getJob().getPayload());
            document.setStatus(context.getJob().getStatus());
            document.setCompletedAt(LocalDateTime.now());
            
            mongoTemplate.save(document);
            log.info("Saved success record in MongoDB for Job {}", context.getJob().getId());

            RetryPayload payload = context.getJob().getPayload();
            if (payload != null && payload.getUpdateMongoDb() != null) {
                payload.getUpdateMongoDb().setStatus("SUCCESS");
                payload.getUpdateMongoDb().setMessage("Registro guardado en MongoDB correctamente");
                jobPersistenceService.save(context.getJob());
            }
        } catch (Exception e) {
            throw new RuntimeException("MongoDB save failed", e);
        }
    }

    @Override
    protected String getStepName() {
        return "UPDATE_MONGO_STEP";
    }
}
