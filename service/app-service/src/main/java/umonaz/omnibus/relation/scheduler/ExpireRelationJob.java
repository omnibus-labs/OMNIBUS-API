package umonaz.omnibus.relation.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.relation.port.in.ExpireRelationService;
import umonaz.omnibus.scheduler.ScheduledJob;

/**
 * 보관 기간이 지난 친구 요청을 주기적으로 만료 처리하는 배치.
 */
@Slf4j
@Component
public class ExpireRelationJob implements ScheduledJob {

    private final ExpireRelationService expireRelationService;
    private final String cron;

    public ExpireRelationJob(
            final ExpireRelationService expireRelationService,
            @Value("${omnibus.relation.expire-cron:0 10 4 * * *}") final String cron) {
        this.expireRelationService = expireRelationService;
        this.cron = cron;
    }

    @Override
    public String name() {
        return "expire-relation-request";
    }

    @Override
    public String cron() {
        return cron;
    }

    @Override
    public void execute() {
        int expiredCount = expireRelationService.expireOverdueRequests();

        log.info("[ExpireRelationJob] 만료 처리된 친구 요청 count={}", expiredCount);
    }
}
