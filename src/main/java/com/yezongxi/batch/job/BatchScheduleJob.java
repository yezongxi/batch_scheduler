package com.yezongxi.batch.job;

import com.yezongxi.batch.service.BatchScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BatchScheduleJob implements Job {
    @Autowired
    private BatchScheduleService batchScheduleService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("=== Batch Schedule Job Started ===");
        try {
            batchScheduleService.startBatchTask("BATCH_001", "Daily Batch Task");
            log.info("=== Batch Schedule Job Completed ===");
        } catch (Exception e) {
            log.error("Error in batch schedule job", e);
            throw new JobExecutionException("Batch schedule job failed", e);
        }
    }
}
