package umonaz.omnibus.users.dto;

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

    public static OnboardResponse of(final Users user) {
        return OnboardResponse.builder()
                .userId(user.getId().toString())
                .doorId(user.getDoor() == null ? null : user.getDoor().getId().toString())
                .roomId(user.getRoom() == null ? null : user.getRoom().getId().toString())
                .build();
    }
}
