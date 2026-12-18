package umonaz.omnibus.door.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.domain.model.CurrentSign;

@SuperBuilder
@Getter
@RequiredArgsConstructor
@JsonPropertyOrder({"id", "catalogId", "name", "imageUrl", "settings"})
@Schema(
        description = "문에 붙은 표지판. id·catalogId 는 카탈로그 표지판 UUID(PATCH currentSign[].signId 에 넣는 값), "
                + "name 은 표시 이름이다. 저장된 배치값(position, width, aspectRatio, placedSignId 등)은 같은 객체에 펼쳐져 내려간다.")
public final class CurrentSignResponse extends CurrentDecorationResponse {

    private static final Set<String> TYPED_FIELDS = Set.of("id", "catalogId", "name", "imageUrl");

    @Schema(
            description = "카탈로그 표지판 UUID. PATCH /api/mydoor 의 currentSign[].signId 에 그대로 넣는다",
            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private final String catalogId;

    @Schema(description = "표지판 표시 이름. GET /api/doors/decoration 의 SignResponse.name 과 같다", example = "표지판 B")
    private final String name;

    public static List<CurrentSignResponse> of(final List<CurrentSign> currentSigns) {
        if (currentSigns.isEmpty()) {
            return List.of();
        }
        return currentSigns.stream()
                .collect(Collectors.toMap(
                        cs -> cs.getSign().getId(), cs -> cs, (existing, duplicate) -> existing, LinkedHashMap::new))
                .values()
                .stream()
                .map(currentSign -> (CurrentSignResponse) CurrentSignResponse.builder()
                        .id(currentSign.getSign().getId().toString())
                        .catalogId(currentSign.getSign().getId().toString())
                        .name(currentSign.getSign().getName())
                        .imageUrl(currentSign.getSign().getImage().getFullURI())
                        .settings(withoutTypedFields(
                                currentSign.getCurrentSignSetting().getSettings()))
                        .build())
                .toList();
    }

    private static Map<String, Object> withoutTypedFields(final Map<String, Object> settings) {
        if (Objects.isNull(settings) || settings.keySet().stream().noneMatch(TYPED_FIELDS::contains)) {
            return settings;
        }
        final Map<String, Object> filtered = new LinkedHashMap<>(settings);
        filtered.keySet().removeAll(TYPED_FIELDS);
        return filtered;
    }
}
