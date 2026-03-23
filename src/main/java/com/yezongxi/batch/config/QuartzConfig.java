package com.yezongxi.batch.config;

import com.yezongxi.batch.job.BatchScheduleJob;
import com.yezongxi.batch.job.BatchMonitorJob;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class QuartzConfig {
    @Value("${app.schedule.batch-job-cron}")
    private String batchJobCron;
    @Value("${app.schedule.monitor-job-cron}")
    private String monitorJobCron;

    @Bean
    public JobDetail batchScheduleJobDetail() {
        return JobBuilder.newJob(BatchScheduleJob.class)
                .withIdentity("batchScheduleJob", "batchGroup")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger batchScheduleTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(batchScheduleJobDetail())
                .withIdentity("batchScheduleTrigger", "batchGroup")
                .withSchedule(CronScheduleBuilder.cronSchedule(batchJobCron))
                .build();
    }

    @Bean
    public JobDetail batchMonitorJobDetail() {
        return JobBuilder.newJob(BatchMonitorJob.class)
                .withIdentity("batchMonitorJob", "batchGroup")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger batchMonitorTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(batchMonitorJobDetail())
                .withIdentity("batchMonitorTrigger", "batchGroup")
                .withSchedule(CronScheduleBuilder.cronSchedule(monitorJobCron))
                .build();
    }
}
