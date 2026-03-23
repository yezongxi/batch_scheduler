package com.yezongxi.batch.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BatchTask implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String taskCode;
    private String taskName;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String errorMessage;
    private Integer retryCount;
    private Integer maxRetryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
