package com.broker.retry.chain;

import com.broker.retry.chain.steps.RestCallHandler;
import com.broker.retry.chain.steps.SendEmailHandler;
import com.broker.retry.chain.steps.UpdateDbHandler;
import com.broker.retry.chain.steps.UpdateMongoHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RetryChainExecutor {

    private final RestCallHandler restCallHandler;
    private final SendEmailHandler sendEmailHandler;
    private final UpdateDbHandler updateDbHandler;
    private final UpdateMongoHandler updateMongoHandler;

    public void executeChain(RetryContext context) {
        // Assemble chain
        restCallHandler.setNext(sendEmailHandler);
        sendEmailHandler.setNext(updateDbHandler);
        updateDbHandler.setNext(updateMongoHandler);

        // Execute chain
        restCallHandler.handle(context);
    }
}
