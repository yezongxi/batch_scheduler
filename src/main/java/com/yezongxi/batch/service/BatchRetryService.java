package com.yezongxi.batch.service;

import com.yezongxi.batch.entity.BatchRetryRecord;

public interface BatchRetryService {
    BatchRetryRecord createRetryRecord(Integer taskId, String reason) throws Exception;
    void executePreRetrySql(Integer taskId, String sql) throws Exception;
    void retryFailedTask(Integer taskId) throws Exception;
    boolean canRetry(Integer taskId);
}
