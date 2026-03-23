package com.yezongxi.batch.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BatchRetryRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer taskId;
    private Integer retryTimes;
    private String preRetrySql;
    private String retryReason;
    private String retryStatus;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
