package com.broker.retry.chain.steps;

import com.broker.retry.chain.RetryContext;
import com.broker.retry.chain.RetryHandler;
import com.broker.retry.domain.entity.RetryPayload;
import com.broker.retry.service.ErrorNotificationService;
import com.broker.retry.service.JobPersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SendEmailHandler extends RetryHandler {

    public SendEmailHandler(JobPersistenceService jobPersistenceService, 
                            ErrorNotificationService errorNotificationService) {
        super(jobPersistenceService, errorNotificationService);
    }

    @Override
    protected void process(RetryContext context) {
        log.info("Executing Step B: Send Email for Job {}", context.getJob().getId());
        try {
            // Simulated Email Sending
            log.info("Email sent successfully!");
            
            RetryPayload payload = context.getJob().getPayload();
            if (payload != null) {
                payload.getSendEmail().setStatus("SUCCESS");
                payload.getSendEmail().setMessage("Correo enviado correctamente");
                jobPersistenceService.save(context.getJob());
            }
        } catch (Exception e) {
            throw new RuntimeException("Email sending failed", e);
        }
    }

    @Override
    protected String getStepName() {
        return "SEND_EMAIL_STEP";
    }
}
