package umonaz.omnibus.door.domain.projection;

import java.util.UUID;

/**
 * 문 표면 위에 이미 무언가가 놓여 있는 지점. 문 영역 기준 상대 좌표(0.0~1.0, 좌상단 원점)다.
 *
 * <p>전단지와 포스트잇은 서로 다른 애그리거트지만 같은 문 표면을 나눠 쓴다. 새 전단지 자리를 고를 때
 * 「이미 차 있는 곳」을 한 형태로 모아 보려고 둔 조회 전용 타입이다. 엔티티 전체를 읽으면 배치가 문 하나마다
 * 포스트잇 본문과 작성자까지 끌고 오게 된다.
 */
public record DoorPosition(UUID doorId, Double dx, Double dy) {}
