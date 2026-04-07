package com.broker.retry.domain.repository;

import com.broker.retry.domain.entity.PaymentRetryJob;
import com.broker.retry.domain.entity.RetryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRetryJobRepository extends JpaRepository<PaymentRetryJob, Long> {
    List<PaymentRetryJob> findByStatus(RetryStatus status);
}
