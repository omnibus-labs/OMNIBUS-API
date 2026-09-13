package umonaz.omnibus.api.door.response.door.nested;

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

/**
 * 문에 붙은 표지판 하나. {@code GET /api/mydoor} · {@code GET /api/door/by-user/{userId}} 의 {@code signs[]} 원소다.
 *
 * <p>{@code catalogId} 는 카탈로그 표지판 UUID 이고, {@code PATCH /api/mydoor} 의 {@code currentSign[].signId} 에 그대로 넣는
 * 값이다. 예전에는 이 필드에 표시 이름(예: 「표지판 B」)이 들어가 있었다. 앱이 조회 값을 그대로 저장 요청에 실으면 서버가 UUID 로
 * 읽지 못해 표지판이 있는 저장만 실패했다. 이름은 {@code name} 으로 따로 내린다({@code GET /api/doors/decoration} 의
 * {@code SignResponse.name} 과 같은 뜻).
 *
 * <p>{@code id} 도 지금은 같은 카탈로그 UUID 다. 배치 인스턴스 id 로 쓰는 것은 별도 협의 대상이라 바꾸지 않는다.
 */
@SuperBuilder
@Getter
@RequiredArgsConstructor
@JsonPropertyOrder({"id", "catalogId", "name", "imageUrl", "settings"})
@Schema(
        description = "문에 붙은 표지판. id·catalogId 는 카탈로그 표지판 UUID(PATCH currentSign[].signId 에 넣는 값), "
                + "name 은 표시 이름이다. 저장된 배치값(position, width, aspectRatio, placedSignId 등)은 같은 객체에 펼쳐져 내려간다.")
public final class CurrentSignResponse extends CurrentDecorationResponse {

    /**
     * 응답에서 타입이 정해진 필드 이름. 저장된 배치값에 같은 키가 있으면 응답에서 뺀다.
     *
     * <p>배치값은 앱이 보낸 Map 을 그대로 저장한 JSON 이고 {@code @JsonAnyGetter} 로 같은 객체에 펼쳐진다. 앱이 조회한 표지판
     * 객체를 통째로 {@code settings} 에 실어 저장한 적이 있으면 {@code "catalogId": "표지판 B"} 같은 키가 남아 있을 수 있는데, 그러면
     * 응답에 같은 키가 두 번 나가고 대부분의 JSON 파서가 뒤의 값을 택한다. 여기서 고친 {@code catalogId} 가 저장된 옛 값에 도로 덮인다.
     */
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
