package com.broker.retry.domain.document;

import com.broker.retry.domain.entity.RetryPayload;
import com.broker.retry.domain.entity.RetryStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@Document(collection = "retry_jobs_history")
public class MongoRetryJobDocument {
    
    @Id
    private String id;
    private Long postgresJobId;
    private String jobType;
    private RetryPayload payload;
    private RetryStatus status;
    private LocalDateTime completedAt;
}
