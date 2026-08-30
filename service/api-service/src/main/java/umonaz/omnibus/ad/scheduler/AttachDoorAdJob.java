package umonaz.omnibus.ad.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.port.in.AttachDoorAdService;
import umonaz.omnibus.scheduler.ScheduledJob;

/**
 * 미접속 문에 전단지를 붙이는 배치.
 *
 * <p>기본 주기는 10분이다. 부착 여부는 실행 주기가 아니라 마지막 접속으로부터의 경과 시간으로 정해지므로
 * 자주 돈다고 전단지가 더 붙지는 않는다. 12시간마다 돌리면 12시간을 갓 넘긴 문이 최대 12시간을 더 기다려야
 * 첫 장을 받는다.
 */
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
