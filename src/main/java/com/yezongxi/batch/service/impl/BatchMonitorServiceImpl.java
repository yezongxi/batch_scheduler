package com.yezongxi.batch.service.impl;

import com.yezongxi.batch.entity.BatchTask;
import com.yezongxi.batch.entity.BatchTaskLog;
import com.yezongxi.batch.mapper.BatchTaskMapper;
import com.yezongxi.batch.mapper.BatchTaskLogMapper;
import com.yezongxi.batch.service.BatchMonitorService;
import com.yezongxi.batch.service.BatchRetryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
public class BatchMonitorServiceImpl implements BatchMonitorService {
    @Autowired
    private BatchTaskMapper batchTaskMapper;
    @Autowired
    private BatchTaskLogMapper batchTaskLogMapper;
    @Autowired
    private BatchRetryService batchRetryService;

    @Override
    public void monitorFailedTasks() {
        log.info("Monitoring failed tasks...");
        List<BatchTask> failedTasks = batchTaskMapper.selectFailedTasks();
        for (BatchTask task : failedTasks) {
            log.info("Found failed task: id={}, code={}", task.getId(), task.getTaskCode());
            try {
                if (batchRetryService.canRetry(task.getId())) {
                    log.info("Retrying task: id={}", task.getId());
                    batchRetryService.retryFailedTask(task.getId());
                } else {
                    log.warn("Task cannot retry: id={}", task.getId());
                }
            } catch (Exception e) {
                log.error("Error retrying task: id={}", task.getId(), e);
                logTaskMessage(task.getId(), "ERROR", "Retry failed: " + e.getMessage());
            }
        }
    }

    @Override
    public List<BatchTask> getFailedTasks() {
        return batchTaskMapper.selectFailedTasks();
    }

    @Override
    public void logTaskMessage(Integer taskId, String level, String message) {
        log.info("Logging: taskId={}, level={}", taskId, level);
        BatchTaskLog taskLog = new BatchTaskLog();
        taskLog.setTaskId(taskId);
        taskLog.setLogLevel(level);
        taskLog.setLogMessage(message);
        batchTaskLogMapper.insert(taskLog);
    }
}
