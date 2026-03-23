package com.yezongxi.batch.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BatchTaskLog implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer taskId;
    private String logLevel;
    private String logMessage;
    private LocalDateTime createdAt;
}
