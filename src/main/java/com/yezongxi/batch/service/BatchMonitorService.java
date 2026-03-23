package com.yezongxi.batch.service;

import com.yezongxi.batch.entity.BatchTask;
import java.util.List;

public interface BatchMonitorService {
    void monitorFailedTasks();
    List<BatchTask> getFailedTasks();
    void logTaskMessage(Integer taskId, String level, String message);
}
