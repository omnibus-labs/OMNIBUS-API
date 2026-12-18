package umonaz.omnibus.scheduler;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

@Slf4j
@Configuration
@EnableScheduling
public class ScheduledJobConfig implements SchedulingConfigurer, DisposableBean {

    private final List<ScheduledJob> scheduledJobs;
    private final ThreadPoolTaskScheduler taskScheduler;

    public ScheduledJobConfig(
            final ObjectProvider<ScheduledJob> scheduledJobs,
            @Value("${omnibus.scheduler.pool-size:2}") final int poolSize) {
        this.scheduledJobs = scheduledJobs.orderedStream().toList();
        this.taskScheduler = createTaskScheduler(poolSize);
    }

    @Override
    public void configureTasks(final ScheduledTaskRegistrar registrar) {
        registrar.setTaskScheduler(taskScheduler);

        scheduledJobs.forEach(scheduledJob -> {
            log.info("[ScheduledJob] 등록 name={} cron={}", scheduledJob.name(), scheduledJob.cron());
            registrar.addCronTask(() -> execute(scheduledJob), scheduledJob.cron());
        });
    }

    @Override
    public void destroy() {
        taskScheduler.shutdown();
    }

    private ThreadPoolTaskScheduler createTaskScheduler(final int poolSize) {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(poolSize);
        scheduler.setThreadNamePrefix("omnibus-scheduler-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.initialize();
        return scheduler;
    }

    private void execute(final ScheduledJob scheduledJob) {
        try {
            scheduledJob.execute();
        } catch (Exception e) {
            log.error("[ScheduledJob] 실행 실패 name={}", scheduledJob.name(), e);
        }
    }
}
