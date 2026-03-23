package com.yezongxi.batch.service;

import com.yezongxi.batch.entity.BatchTask;

public interface BatchScheduleService {
    BatchTask startBatchTask(String taskCode, String taskName) throws Exception;
    boolean invokeBatchProject(BatchTask task) throws Exception;
    void updateTaskStatus(Integer taskId, String status, String errorMessage);
}
