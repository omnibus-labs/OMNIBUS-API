package umonaz.omnibus.scheduler;

/**
 * 주기적으로 실행되는 배치 작업을 나타낸다.
 *
 * <p>이 인터페이스를 구현한 빈은 {@link ScheduledJobConfig} 가 애플리케이션 기동 시 자동으로 크론 스케줄에 등록한다.
 * 새로운 배치 작업이 필요하면 별도의 스케줄러 설정 없이 이 인터페이스를 구현한 빈을 등록하기만 하면 된다.
 */
public interface ScheduledJob {

    /**
     * 실행 로그에 표시할 작업 이름
     */
    String name();

    /**
     * Spring 크론 표현식 (초 분 시 일 월 요일)
     */
    String cron();

    /**
     * 실제 배치 로직. 예외가 발생해도 스케줄 자체는 중단되지 않는다.
     */
    void execute();
}
