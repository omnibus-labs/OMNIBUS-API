package umonaz.omnibus.place.port.out;

import java.util.UUID;

/**
 * 빈소 위치 검색 호출량 제한.
 *
 * <p>이 API 는 카카오 로컬 API 를 대신 부르는 창구라, 한 사람의 호출이 서비스 전체가 하루에 쓸 수 있는 카카오 할당량을 갉아먹는다. 로그인만 하면
 * 부를 수 있으므로 「로그인한 사용자」와 「자동화된 스크립트」를 서버가 구분하지 못한다. 사람당 상한이 그 둘을 가르는 유일한 선이다.
 *
 * <p>포트로 두는 이유는 저장소가 Redis 이기 때문이다. 서비스 모듈이 Redis 타입을 직접 알면 그 모듈의 테스트를 돌리는 데도 Redis 의존성이
 * 따라붙는다.
 */
public interface PlaceSearchRateLimiter {

    /**
     * 이번 호출을 한 번 차감한다.
     *
     * @param userId 로그인 사용자 ID
     * @return 아직 한도 안이면 {@code true}, 한도를 넘겼으면 {@code false}
     */
    boolean tryConsume(UUID userId);
}
