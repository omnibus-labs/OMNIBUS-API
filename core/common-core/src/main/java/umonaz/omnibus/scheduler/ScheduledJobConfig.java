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

/**
 * {@link ScheduledJob} 구현 빈을 모두 찾아 크론 스케줄에 등록하는 공통 설정.
 *
 * <p>작업별로 @Scheduled 를 선언하지 않고 빈 등록만으로 스케줄이 추가되므로, 이후 다른 배치 작업도 동일한 방식으로 재사용할 수 있다.
 *
 * <p>스케줄러는 빈으로 노출하지 않는다. ThreadPoolTaskScheduler 는 Executor 이기도 해서 빈으로 등록하면
 * Spring Boot 의 applicationTaskExecutor 자동 구성이 물러나고, @Async 작업까지 이 스케줄러 풀에서 실행되기 때문이다.
 */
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
            // 한 작업의 실패가 다음 실행이나 다른 작업에 영향을 주지 않도록 삼킨다.
            log.error("[ScheduledJob] 실행 실패 name={}", scheduledJob.name(), e);
        }
    }
}
