package com.broker.retry.service;

import com.broker.retry.domain.entity.BaseRetryJob;
import com.broker.retry.domain.entity.OrderRetryJob;
import com.broker.retry.domain.entity.PaymentRetryJob;
import com.broker.retry.domain.entity.ProductRetryJob;
import com.broker.retry.domain.repository.OrderRetryJobRepository;
import com.broker.retry.domain.repository.PaymentRetryJobRepository;
import com.broker.retry.domain.repository.ProductRetryJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobPersistenceService {
    private final PaymentRetryJobRepository paymentRepo;
    private final OrderRetryJobRepository orderRepo;
    private final ProductRetryJobRepository productRepo;

    public void save(BaseRetryJob job) {
        if (job instanceof PaymentRetryJob) {
            paymentRepo.save((PaymentRetryJob) job);
        } else if (job instanceof OrderRetryJob) {
            orderRepo.save((OrderRetryJob) job);
        } else if (job instanceof ProductRetryJob) {
            productRepo.save((ProductRetryJob) job);
        }
    }
}
