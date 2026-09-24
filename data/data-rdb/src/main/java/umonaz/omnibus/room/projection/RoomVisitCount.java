package umonaz.omnibus.room.projection;

/**
 * 방 주인이 보는 조회수. 오늘과 누적을 한 번에 읽는다.
 *
 * <p>둘 다 「같은 사람 · 같은 날」을 한 번으로 센 값이다. 방문 기록이 이미 그 단위로 쌓이므로 여기서 더 걸러 내지 않는다.
 *
 * <p>같은 규칙을 전 기간에 적용한 값이라 누적은 언제나 오늘보다 크거나 같다.
 */
public record RoomVisitCount(long todayVisitCount, long totalVisitCount) {}
