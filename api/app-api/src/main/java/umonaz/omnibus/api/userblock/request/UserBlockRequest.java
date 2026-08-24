package umonaz.omnibus.api.userblock.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 사용자 차단 요청.
 *
 * <p>대상은 사용자 ID 로만 받는다. 차단이 시작되는 지점(피드 「차단하기」, 프로필)은 모두 상대 ID 를 이미 들고 있어, 고유번호로 사람을 찾는 경로는 아직
 * 없다. 「고유번호로 차단」 화면이 생기면 그때 필드를 늘린다.
 */
public record UserBlockRequest(
        @Schema(description = "차단할 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
                @NotBlank(message = "차단할 사용자 ID 는 필수입니다.", groups = Create.class)
                @ValidUUID(groups = Create.class)
                String blockedUserId) {

    public UUID toBlockedUserId() {
        return UUID.fromString(blockedUserId);
    }
}
