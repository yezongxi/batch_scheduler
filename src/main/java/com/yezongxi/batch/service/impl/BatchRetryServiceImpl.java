package com.yezongxi.batch.service.impl;

import com.yezongxi.batch.entity.BatchTask;
import com.yezongxi.batch.entity.BatchRetryRecord;
import com.yezongxi.batch.mapper.BatchTaskMapper;
import com.yezongxi.batch.mapper.BatchRetryRecordMapper;
import com.yezongxi.batch.service.BatchRetryService;
import com.yezongxi.batch.util.SqlExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Slf4j
@Service
public class BatchRetryServiceImpl implements BatchRetryService {
    @Autowired
    private BatchTaskMapper batchTaskMapper;
    @Autowired
    private BatchRetryRecordMapper batchRetryRecordMapper;
    @Autowired
    private SqlExecutor sqlExecutor;
    @Value("${app.retry.max-retry-count:3}")
    private int maxRetryCount;
    @Value("${app.retry.pre-retry-sql:}")
    private String preRetrySql;

    @Override
    public BatchRetryRecord createRetryRecord(Integer taskId, String reason) throws Exception {
        log.info("Creating retry record: taskId={}", taskId);
        BatchRetryRecord record = new BatchRetryRecord();
        record.setTaskId(taskId);
        record.setRetryTimes(1);
        record.setRetryReason(reason);
        record.setPreRetrySql(preRetrySql);
        record.setRetryStatus("PENDING");
        batchRetryRecordMapper.insert(record);
        return record;
    }

    @Override
    public void executePreRetrySql(Integer taskId, String sql) throws Exception {
        if (sql == null || sql.trim().isEmpty()) {
            log.info("No pre-retry SQL for taskId={}", taskId);
            return;
        }
        log.info("Executing pre-retry SQL: taskId={}", taskId);
        try {
            sqlExecutor.executeSql(sql);
            log.info("Pre-retry SQL executed successfully");
        } catch (Exception e) {
            log.error("Error executing pre-retry SQL", e);
            throw e;
        }
    }

    @Override
    public void retryFailedTask(Integer taskId) throws Exception {
        log.info("Retrying failed task: taskId={}", taskId);
        BatchTask task = batchTaskMapper.selectById(taskId);
        if (task == null) {
            log.warn("Task not found: taskId={}", taskId);
            return;
        }
        if (!canRetry(taskId)) {
            log.warn("Task cannot retry: taskId={}", taskId);
            return;
        }
        try {
            executePreRetrySql(taskId, preRetrySql);
        } catch (Exception e) {
            log.error("Error in pre-retry SQL", e);
        }
        try {
            task.setStatus("RUNNING");
            task.setRetryCount(task.getRetryCount() + 1);
            task.setStartTime(LocalDateTime.now());
            batchTaskMapper.updateById(task);
            log.info("Task retried: taskId={}, count={}", taskId, task.getRetryCount());
        } catch (Exception e) {
            log.error("Error retrying task", e);
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            batchTaskMapper.updateById(task);
            throw e;
        }
    }

    @Override
    public boolean canRetry(Integer taskId) {
        BatchTask task = batchTaskMapper.selectById(taskId);
        if (task == null) {
            return false;
        }
        return task.getRetryCount() < task.getMaxRetryCount();
    }
}
