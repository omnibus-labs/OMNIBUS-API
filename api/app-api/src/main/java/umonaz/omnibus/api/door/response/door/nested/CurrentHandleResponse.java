package umonaz.omnibus.api.door.response.door.nested;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;

@SuperBuilder
@Getter
@RequiredArgsConstructor

/** 직렬화 순서 지정 */
@JsonPropertyOrder({"id", "catalogId", "imageUrl", "settings"})
public final class CurrentHandleResponse extends CurrentDecorationResponse {

    public static CurrentHandleResponse of(
            final Paint paint, final Handle handle, final CurrentHandleSetting currentHandleSettings) {
        if (Objects.isNull(handle)) {
            return null;
        }

        String imageUrl = null;
        if (Objects.nonNull(paint)) {
            Optional<HandleVariant> findImageUrl = handle.getVariants().stream()
                    .filter(variant -> variant.getSlot().equalsIgnoreCase(paint.getHandleColorName()))
                    .findAny();

            if (findImageUrl.isPresent()) {
                imageUrl = findImageUrl.get().getImage().getFullURI();
            }
        }

        imageUrl = (Objects.isNull(imageUrl)) ? handle.getImage().getFullURI() : imageUrl;

        return CurrentHandleResponse.builder()
                .id(handle.getId().toString())
                .imageUrl(imageUrl)
                .settings(currentHandleSettings.getSettings())
                .build();
    }

    public static CurrentHandleResponse of(final Handle handle, final CurrentHandleSetting currentHandleSettings) {
        if (Objects.isNull(handle)) {
            return null;
        }
        return CurrentHandleResponse.builder()
                .id(handle.getId().toString())
                .imageUrl(handle.getImage().getFullURI())
                .settings(currentHandleSettings.getSettings())
                .build();
    }

    /**
     * Universe 목록용 slim 변환 — layout(position/size) 을 응답에서 제외한다.
     *
     * <p>손잡이는 종류마다 위치·크기가 고정이므로 노드마다 layout 을 반복 전달할 필요가 없다. 클라이언트는 {@code GET /api/doors/decoration} 카탈로그에서 id 로
     * lookup 한다.
     */
    public static CurrentHandleResponse ofSlim(final Handle handle) {
        if (Objects.isNull(handle)) {
            return null;
        }
        return CurrentHandleResponse.builder()
                .id(handle.getId().toString())
                .imageUrl(handle.getImage().getFullURI())
                .settings(Collections.emptyMap())
                .build();
    }
}
