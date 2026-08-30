package umonaz.omnibus.room.rdb.core.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.room.RoomErrorCode;
import umonaz.omnibus.room.exception.NotSupportedVisitPermissionException;

/**
 * 방문 권한. My Room 「권한」 설정값이자 타인의 방 입장 가부를 가르는 유일한 기준이다.
 *
 * <p>피드의 도어 목록은 캐시·페이지네이션 때문에 스냅샷이 낡을 수 있어, 문 손잡이를 누른 시점에 서버가 이 값으로 다시 판단한다. 입장 판단이 갈리는 곳이 여러
 * 군데면 표시(GET)와 실제 방 데이터 로드의 결론이 어긋나므로, 규칙을 {@link #allows(UUID, UUID, boolean)} 한 곳에만 둔다.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum VisitPermission {

    /** 모두 개방 */
    OPEN_TO_ALL("모두 개방", null),

    /** 인연에게만 */
    INYEON_ONLY("인연에게만", RoomErrorCode.FORBIDDEN_NOT_INYEON),

    /** 나만 보기 */
    PRIVATE_ONLY("나만 보기", RoomErrorCode.FORBIDDEN_PRIVATE);

    private final String description;

    /**
     * 입장을 막을 때 쓰는 에러 코드. 막힐 일이 없는 {@link #OPEN_TO_ALL} 은 값이 없다.
     *
     * <p>판정 조회의 {@code reasonCode} 와 방 데이터 조회의 403 {@code errorCode} 를 이 하나에서 뽑아, 두 API 가 같은 상황에
     * 다른 값을 내려보내지 않게 한다.
     */
    private final RoomErrorCode deniedErrorCode;

    /**
     * 뷰어가 이 권한의 방에 들어갈 수 있는지.
     *
     * <p>주인은 어떤 설정이든 자기 방에 들어간다. 「나만 보기」로 바꾼 뒤 본인이 잠기는 일이 없어야 한다.
     *
     * @param ownerUserId 방 주인
     * @param viewerUserId 입장을 시도하는 로그인 사용자
     * @param inyeon 두 사용자가 인연(수락 완료)인지
     */
    public boolean allows(final UUID ownerUserId, final UUID viewerUserId, final boolean inyeon) {
        final boolean owner = ownerUserId.equals(viewerUserId);
        return switch (this) {
            case OPEN_TO_ALL -> true;
            case INYEON_ONLY -> owner || inyeon;
            case PRIVATE_ONLY -> owner;
        };
    }

    /** 입장이 막혔을 때 클라이언트가 토스트·다이얼로그 문구를 고르는 코드. 막힐 일이 없는 권한은 값이 없다. */
    public String getDeniedReasonCode() {
        return Objects.isNull(this.deniedErrorCode) ? null : this.deniedErrorCode.code();
    }

    /**
     * 요청 본문의 문자열을 권한으로 해석한다.
     *
     * <p>Jackson 기본 변환은 알 수 없는 값을 {@code HttpMessageNotReadableException} 으로 던져 500 이 되므로, 다른 enum
     * (Status 등)과 같이 도메인 예외로 바꿔 400 을 돌려준다.
     */
    @JsonCreator
    public static VisitPermission of(final String value) {
        return Stream.of(values())
                .filter(permission -> permission.name().equalsIgnoreCase(value))
                .findAny()
                .orElseThrow(NotSupportedVisitPermissionException::new);
    }
}
