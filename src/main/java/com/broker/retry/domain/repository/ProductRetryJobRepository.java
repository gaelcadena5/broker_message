package com.broker.retry.domain.repository;

import com.broker.retry.domain.entity.ProductRetryJob;
import com.broker.retry.domain.entity.RetryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRetryJobRepository extends JpaRepository<ProductRetryJob, Long> {
    List<ProductRetryJob> findByStatus(RetryStatus status);
}
