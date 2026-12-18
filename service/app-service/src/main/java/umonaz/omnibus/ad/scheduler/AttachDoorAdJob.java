package umonaz.omnibus.ad.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.port.in.AttachDoorAdService;
import umonaz.omnibus.scheduler.ScheduledJob;

@Slf4j
@Component
public class AttachDoorAdJob implements ScheduledJob {

    private final AttachDoorAdService attachDoorAdService;
    private final String cron;

    public AttachDoorAdJob(
            final AttachDoorAdService attachDoorAdService,
            @Value("${omnibus.ad.attach-cron:0 */10 * * * *}") final String cron) {
        this.attachDoorAdService = attachDoorAdService;
        this.cron = cron;
    }

    @Override
    public String name() {
        return "attach-door-ad";
    }

    @Override
    public String cron() {
        return cron;
    }

    @Override
    public void execute() {
        int attachedCount = attachDoorAdService.attachToIdleDoors();

        if (attachedCount > 0) {
            log.info("[AttachDoorAdJob] 부착한 전단지 count={}", attachedCount);
        }
    }
}
