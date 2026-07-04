package umonaz.omnibus.api.door.response.door.nested;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.door.domain.model.CurrentSign;

@SuperBuilder
@Getter
@RequiredArgsConstructor

/** 직렬화 순서 지정 */
@JsonPropertyOrder({"id", "catalogId", "imageUrl", "settings"})
public final class CurrentSignResponse extends CurrentDecorationResponse {

    private final String catalogId;

    public static List<CurrentSignResponse> of(final List<CurrentSign> currentSigns) {
        if (currentSigns.isEmpty()) {
            return List.of();
        }
        return currentSigns.stream()
                .map(currentSign -> {
                    Sign sign = currentSign.getSign();
                    return (CurrentSignResponse) CurrentSignResponse.builder()
                            .id(sign.getId().toString())
                            .imageUrl(sign.getImage() != null ? sign.getImage().getFullURI() : null)
                            .settings(currentSign.getCurrentSignSetting().getSettings())
                            .catalogId(sign.getName())
                            .build();
                })
                .toList();
    }
}
