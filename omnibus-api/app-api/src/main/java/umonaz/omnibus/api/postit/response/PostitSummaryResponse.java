package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;

@RequiredArgsConstructor
@Builder
@Getter
public final class PostitSummaryResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    /** 문 위에서의 상대 좌표 */
    @JsonProperty("position")
    private final PositionResponse positionResponse;

    /** 포스트잇 색상 이름  */
    private final String color;

    public static PostitSummaryResponse of(final Postit postit){
        return PostitSummaryResponse.builder()
                                    .postitId(postit.getId().toString())
                                    .color(postit.getColor().getValue())
                                    .positionResponse( PositionResponse.of(postit.getPosition()) )
                                    .build();
    }
}
