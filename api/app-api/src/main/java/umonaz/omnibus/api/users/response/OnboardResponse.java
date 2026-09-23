package umonaz.omnibus.api.users.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;

@Getter
@RequiredArgsConstructor
@Builder
public final class OnboardResponse {

    private final String userId;
    private final String doorId;
    private final String roomId;

    /**
     * 온보딩 결과를 응답으로 옮긴다.
     *
     * <p>door/room 이 비어 있으면 id 를 null 로 내린다. 온보딩은 둘을 모두 채운 뒤 돌아오므로 정상 경로에서 null 이 나올 일은 없지만, 예전에는
     * room 이 빈 사용자에게 여기서 NPE 가 나 가입 자체가 500 으로 끝났고 앱은 이를 「본인인증 실패」로 보여 주었다. 가입과 동의 저장은 이미 커밋된 뒤라
     * 응답 조립 실패로 되돌릴 것이 없고, 빠진 쪽은 {@code GET /api/mydoor} 와 방 조회가 없으면 만들어 채운다.
     */
    public static OnboardResponse of(final Users user) {
        return OnboardResponse.builder()
                .userId(user.getId().toString())
                .doorId(user.getDoor() == null ? null : user.getDoor().getId().toString())
                .roomId(user.getRoom() == null ? null : user.getRoom().getId().toString())
                .build();
    }
}
