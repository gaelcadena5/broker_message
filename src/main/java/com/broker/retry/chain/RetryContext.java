package com.broker.retry.chain;

import com.broker.retry.domain.entity.BaseRetryJob;

public class RetryContext {
    private final BaseRetryJob job;
    private final String targetUrl; // This will vary based on job type

    public RetryContext(BaseRetryJob job, String targetUrl) {
        this.job = job;
        this.targetUrl = targetUrl;
    }

    public BaseRetryJob getJob() {
        return job;
    }

    public String getTargetUrl() {
        return targetUrl;
    }
}
