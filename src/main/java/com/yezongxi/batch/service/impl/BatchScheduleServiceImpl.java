package com.yezongxi.batch.service.impl;

import com.yezongxi.batch.client.BatchProjectClient;
import com.yezongxi.batch.entity.BatchTask;
import com.yezongxi.batch.mapper.BatchTaskMapper;
import com.yezongxi.batch.service.BatchScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Slf4j
@Service
public class BatchScheduleServiceImpl implements BatchScheduleService {
    @Autowired
    private BatchTaskMapper batchTaskMapper;
    @Autowired
    private BatchProjectClient batchProjectClient;

    @Override
    public BatchTask startBatchTask(String taskCode, String taskName) throws Exception {
        log.info("Starting batch task: code={}, name={}", taskCode, taskName);
        BatchTask task = new BatchTask();
        task.setTaskCode(taskCode);
        task.setTaskName(taskName);
        task.setStatus("PENDING");
        task.setRetryCount(0);
        task.setMaxRetryCount(3);
        batchTaskMapper.insert(task);
        log.info("Batch task created: id={}", task.getId());
        
        try {
            boolean success = invokeBatchProject(task);
            if (success) {
                task.setStatus("RUNNING");
                task.setStartTime(LocalDateTime.now());
                batchTaskMapper.updateById(task);
                log.info("Batch project invoked successfully: taskId={}", task.getId());
            } else {
                task.setStatus("FAILED");
                task.setErrorMessage("Failed to invoke batch project");
                batchTaskMapper.updateById(task);
                log.error("Failed to invoke batch project: taskId={}", task.getId());
            }
        } catch (Exception e) {
            log.error("Error invoking batch project: taskId={}", task.getId(), e);
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            batchTaskMapper.updateById(task);
            throw e;
        }
        return task;
    }

    @Override
    public boolean invokeBatchProject(BatchTask task) throws Exception {
        return batchProjectClient.startBatch(task.getTaskCode(), task.getTaskName());
    }

    @Override
    public void updateTaskStatus(Integer taskId, String status, String errorMessage) {
        BatchTask task = batchTaskMapper.selectById(taskId);
        if (task != null) {
            task.setStatus(status);
            task.setErrorMessage(errorMessage);
            if ("SUCCESS".equals(status)) {
                task.setEndTime(LocalDateTime.now());
            }
            batchTaskMapper.updateById(task);
            log.info("Task status updated: taskId={}, status={}", taskId, status);
        }
    }
}
