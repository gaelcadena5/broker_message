package com.broker.retry.domain.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StepStatus {
    private String status = "PENDING";
    private String message = "N/A";
    
    public StepStatus() {}
    
    public StepStatus(String status, String message) {
        this.status = status;
        this.message = message;
    }
}
