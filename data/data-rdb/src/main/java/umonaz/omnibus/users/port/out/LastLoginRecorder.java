package umonaz.omnibus.users.port.out;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 사용자의 마지막 접속 시각을 기록한다.
 *
 * <p>전단지 부착 배치가 「12시간 미접속」을 판단하는 유일한 기준이라, 로그인 경로가 이 값을 갱신하지 않으면
 * 접속 중인 사용자의 문에도 전단지가 계속 붙는다.
 *
 * <p>엔티티를 읽어 고치지 않고 갱신 쿼리 한 번으로 끝낸다. 인증 경로는 모든 요청이 지나는 길목이라 그때마다
 * {@code Users} 와 그 연관을 불러오면 로그인·토큰 재발급이 그만큼 무거워진다.
 */
public interface LastLoginRecorder {

    public void record(final UUID userId, final LocalDateTime loggedInAt);
}
