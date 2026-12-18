package umonaz.omnibus.userblock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.validator.ValidUUID;

public record UserBlockRequest(
        @Schema(description = "차단할 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
                @NotBlank(message = "차단할 사용자 ID 는 필수입니다.", groups = Create.class)
                @ValidUUID(groups = Create.class)
                String blockedUserId) {

    public UUID toBlockedUserId() {
        return UUID.fromString(blockedUserId);
    }
}
