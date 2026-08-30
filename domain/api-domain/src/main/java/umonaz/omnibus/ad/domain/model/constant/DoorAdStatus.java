package umonaz.omnibus.ad.domain.model.constant;

/**
 * 문에 붙은 전단지 한 장의 상태.
 *
 * <p>삭제해도 행은 남는다. 「누가 언제 지웠는지」가 보상형 광고 정산과 통계의 근거이고, 부착 배치가 「마지막으로 붙인 시각」을
 * 지워진 전단지까지 포함해 읽기 때문이다.
 */
public enum DoorAdStatus {

    /** 문에 붙어 있는 상태. 조회 응답의 ads[] 와 상한 15장 판정에 잡힌다. */
    ACTIVE,

    /** 지워진 상태. 목록에서 빠지지만 이력으로 남는다. */
    DELETED
}
