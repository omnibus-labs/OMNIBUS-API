package umonaz.omnibus.knock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.validator.ValidUUID;

public record KnockRequest(
        @Schema(description = "노크할 문 주인의 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
                @NotBlank(message = "노크할 문 주인의 사용자 ID 는 필수입니다.", groups = Create.class)
                @ValidUUID(groups = Create.class)
                String targetUserId,
        @Schema(
                        description = "「추가 노크 1회」 요청 식별자(멱등 키). 무료 노크면 보내지 않는다."
                                + " 같은 값으로 다시 요청하면 노크를 새로 만들지 않고 먼저 만든 노크를 그대로 돌려준다."
                                + " 이 값만으로는 노크가 만들어지지 않는다 — 자격은 보상형 광고 시청 기록이 판정한다.",
                        example = "pg_20260829_0001",
                        nullable = true)
                @Size(max = Knock.MAX_PAYMENT_ID_LENGTH, message = "요청 식별자가 너무 깁니다.", groups = Create.class)
                String paymentId) {

    public UUID toTargetUserId() {
        return UUID.fromString(targetUserId);
    }
}
