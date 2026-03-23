package com.yezongxi.batch.job;

import com.yezongxi.batch.service.BatchMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BatchMonitorJob implements Job {
    @Autowired
    private BatchMonitorService batchMonitorService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("=== Batch Monitor Job Started ===");
        try {
            batchMonitorService.monitorFailedTasks();
            log.info("=== Batch Monitor Job Completed ===");
        } catch (Exception e) {
            log.error("Error in batch monitor job", e);
        }
    }
}
