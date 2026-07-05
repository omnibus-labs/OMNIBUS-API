package umonaz.omnibus.api.door.response.door.nested;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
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
                .collect(Collectors.toMap(
                        cs -> cs.getSign().getId(),
                        cs -> cs,
                        (existing, duplicate) -> existing,
                        LinkedHashMap::new))
                .values().stream()
                .map(currentSign -> (CurrentSignResponse) CurrentSignResponse.builder()
                        .id(currentSign.getSign().getId().toString())
                        .imageUrl(currentSign.getSign().getImage().getFullURI())
                        .settings(currentSign.getCurrentSignSetting().getSettings())
                        .catalogId(
                                Objects.isNull(currentSign.getSign())
                                        ? null
                                        : currentSign.getSign().getName())
                        .build())
                .toList();
    }
}
