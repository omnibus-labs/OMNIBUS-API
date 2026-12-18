package umonaz.omnibus.doodle.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import umonaz.omnibus.asset.domain.model.Asset;

public record DoodleImageResponse(
        @Schema(
                        description = "문에 붙은 낙서 PNG 의 URL. 낙서가 없으면 null",
                        example = "http://localhost:8808/api/asset/9f2c1b...",
                        nullable = true)
                String doodleImageUrl) {

    public static DoodleImageResponse of(final Asset doodleImage) {
        return new DoodleImageResponse(Objects.isNull(doodleImage) ? null : doodleImage.getFullURI());
    }

    public static DoodleImageResponse empty() {
        return new DoodleImageResponse(null);
    }
}
