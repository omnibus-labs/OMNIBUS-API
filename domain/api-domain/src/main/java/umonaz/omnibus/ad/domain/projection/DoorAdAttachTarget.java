package umonaz.omnibus.ad.domain.projection;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 전단지 부착 배치가 한 문에 대해 판단하는 데 필요한 값 묶음.
 *
 * @param doorId 대상 문
 * @param doorOwnerUserId 문 주인
 * @param lastLoginAt 문 주인의 마지막 접속 시각
 * @param activeCount 지금 붙어 있는 전단지 수
 * @param lastAttachedAt 이 문에 마지막으로 전단지를 붙인 시각. 지워진 전단지도 포함한다. 한 장도 붙은 적 없으면 비어 있다.
 */
public record DoorAdAttachTarget(
        UUID doorId, UUID doorOwnerUserId, LocalDateTime lastLoginAt, long activeCount, LocalDateTime lastAttachedAt) {

    /**
     * 밀린 주기를 세는 기준 시각.
     *
     * <p>마지막 접속과 마지막 부착 중 나중 것이다. 접속 시각만 보면 이미 붙인 몫까지 다시 세어 한 번에 여러 장이
     * 붙고, 부착 시각만 보면 다시 접속했다가 또 자리를 비운 사이가 통째로 빠진다.
     */
    public LocalDateTime countingBaseAt() {
        if (Objects.isNull(lastAttachedAt) || lastAttachedAt.isBefore(lastLoginAt)) {
            return lastLoginAt;
        }
        return lastAttachedAt;
    }
}
