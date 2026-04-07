package com.broker.retry.scheduler;

import com.broker.retry.chain.RetryChainExecutor;
import com.broker.retry.chain.RetryContext;
import com.broker.retry.domain.entity.OrderRetryJob;
import com.broker.retry.domain.entity.PaymentRetryJob;
import com.broker.retry.domain.entity.ProductRetryJob;
import com.broker.retry.domain.entity.RetryStatus;
import com.broker.retry.domain.repository.OrderRetryJobRepository;
import com.broker.retry.domain.repository.PaymentRetryJobRepository;
import com.broker.retry.domain.repository.ProductRetryJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetryJobScheduler {

    private final PaymentRetryJobRepository paymentRepo;
    private final OrderRetryJobRepository orderRepo;
    private final ProductRetryJobRepository productRepo;
    
    private final RetryChainExecutor retryChainExecutor;

    @Scheduled(fixedRateString = "${retry.scheduler.fixed-rate:10000}")
    public void processPendingJobs() {
        log.info("Starting scheduled job to process pending retry messages...");

        processPaymentJobs();
        processOrderJobs();
        processProductJobs();
        
        log.info("Finished scheduled job run.");
    }

    private void processPaymentJobs() {
        List<PaymentRetryJob> pendingJobs = paymentRepo.findByStatus(RetryStatus.PENDING);
        for (PaymentRetryJob job : pendingJobs) {
            job.setStatus(RetryStatus.IN_PROGRESS);
            paymentRepo.save(job);
            
            RetryContext context = new RetryContext(job, "http://payment-service/api/v1/payments/retry");
            retryChainExecutor.executeChain(context);
        }
    }

    private void processOrderJobs() {
        List<OrderRetryJob> pendingJobs = orderRepo.findByStatus(RetryStatus.PENDING);
        for (OrderRetryJob job : pendingJobs) {
            job.setStatus(RetryStatus.IN_PROGRESS);
            orderRepo.save(job);
            
            RetryContext context = new RetryContext(job, "http://order-service/api/v1/orders/retry");
            retryChainExecutor.executeChain(context);
        }
    }

    private void processProductJobs() {
        List<ProductRetryJob> pendingJobs = productRepo.findByStatus(RetryStatus.PENDING);
        for (ProductRetryJob job : pendingJobs) {
            job.setStatus(RetryStatus.IN_PROGRESS);
            productRepo.save(job);
            
            RetryContext context = new RetryContext(job, "http://product-service/api/v1/products/retry");
            retryChainExecutor.executeChain(context);
        }
    }
}
