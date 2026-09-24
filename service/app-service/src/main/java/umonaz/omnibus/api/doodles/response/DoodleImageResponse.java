package umonaz.omnibus.api.doodles.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import umonaz.omnibus.asset.domain.model.Asset;

/**
 * 낙서 저장·삭제 결과.
 *
 * <p>내려주는 값은 문에 붙은 낙서 PNG 의 URL 하나다. GET /api/mydoor 와
 * GET /api/door/by-user/{userId} 의 {@code doodleImageUrl} 과 같은 값이라, 앱은 이 응답만으로 화면을
 * 갱신하고 문을 다시 조회하지 않아도 된다.
 *
 * <p>삭제도 같은 응답을 쓴다. 「지워졌다」는 메시지 대신 지워진 뒤의 상태({@code null})를 내려주면
 * 저장과 삭제가 같은 방식으로 화면에 반영되고, 앱이 두 응답을 다르게 다룰 필요가 없다.
 */
public record DoodleImageResponse(
        @Schema(
                        description = "문에 붙은 낙서 PNG 의 URL. 낙서가 없으면 null",
                        example = "http://localhost:8808/api/asset/9f2c1b...",
                        nullable = true)
                String doodleImageUrl) {

    public static DoodleImageResponse of(final Asset doodleImage) {
        return new DoodleImageResponse(Objects.isNull(doodleImage) ? null : doodleImage.getFullURI());
    }

    /** 낙서를 지운 뒤의 상태. */
    public static DoodleImageResponse empty() {
        return new DoodleImageResponse(null);
    }
}
