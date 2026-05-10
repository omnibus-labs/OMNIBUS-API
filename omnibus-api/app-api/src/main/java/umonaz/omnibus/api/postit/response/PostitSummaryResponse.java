package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

@RequiredArgsConstructor
@Builder
@Getter
public final class PostItSummaryResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    /** 문 위에서의 상대 좌표 */
    @JsonProperty("position")
    private final PositionResponse positionResponse;

    /** 포스트잇 색상 이름  */
    private final String color;

    public static PostItSummaryResponse of(final PostIt postIt) {
        return PostItSummaryResponse.builder()
                .postitId(postIt.getId().toString())
                .color(postIt.getColor().getValue())
                .positionResponse(PositionResponse.of(postIt.getPosition()))
                .build();
    }
}
