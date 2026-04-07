package com.broker.retry.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseRetryJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private RetryPayload payload;

    @Enumerated(EnumType.STRING)
    private RetryStatus status = RetryStatus.PENDING;

    private String errorMessage;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
