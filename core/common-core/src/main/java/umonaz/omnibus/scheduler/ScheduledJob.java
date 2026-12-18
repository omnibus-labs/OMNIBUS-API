package umonaz.omnibus.scheduler;

public interface ScheduledJob {

    /**
     * 실행 로그에 표시할 작업 이름
     */
    String name();

    /**
     * Spring 크론 표현식 (초 분 시 일 월 요일)
     */
    String cron();

    void execute();
}
