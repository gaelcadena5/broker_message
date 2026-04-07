package com.broker.retry.domain.repository;

import com.broker.retry.domain.entity.OrderRetryJob;
import com.broker.retry.domain.entity.RetryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRetryJobRepository extends JpaRepository<OrderRetryJob, Long> {
    List<OrderRetryJob> findByStatus(RetryStatus status);
}
