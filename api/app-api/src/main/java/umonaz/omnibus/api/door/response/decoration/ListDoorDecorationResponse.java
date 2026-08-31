package umonaz.omnibus.api.door.response.decoration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.door.response.decoration.nested.DoorDecorationResponse;

@Getter
@RequiredArgsConstructor
@Builder
@JsonPropertyOrder(value = {"paintResponses", "handleResponses", "signResponses"})
public final class ListDoorDecorationResponse {

    @JsonProperty("handles")
    @Builder.Default
    private final List<HandleResponse> handleResponses = new ArrayList<>();

    @JsonProperty("paints")
    @Builder.Default
    private final List<PaintResponse> paintResponses = new ArrayList<>();

    @JsonProperty("signs")
    @Builder.Default
    private final List<SignResponse> signResponses = new ArrayList<>();

    /**
     * 지우개 정책 안내. 「무료 N회」 같은 문구를 그리는 데 쓴다.
     *
     * <p>항상 실어 보낸다. 선택 필드로 두면 앱이 빠졌을 때를 대비해 지급 횟수를 하드코딩해야 하고, 정책이 바뀌면 서버와 앱이 다른 숫자를
     * 안내한다.
     *
     * <p>잔량은 담지 않는다. 이 응답은 사용자와 무관한 공용 카탈로그라, 사용자별로 달라지는 값이 섞이면 캐시가 남의 잔량을 보여 준다.
     */
    private final EraserPolicyResponse eraserPolicy;

    public static ListDoorDecorationResponse of(final List<DoorDecorationResponse> doorDecorationResponses) {
        ListDoorDecorationResponse listDoorDecorationResponse = ListDoorDecorationResponse.builder()
                .eraserPolicy(EraserPolicyResponse.ofFree())
                .build();

        doorDecorationResponses.stream().forEach(doorDecorationResponse -> {
            if (doorDecorationResponse instanceof HandleResponse handleResponse) {
                listDoorDecorationResponse.getHandleResponses().add(handleResponse);
            }
            if (doorDecorationResponse instanceof PaintResponse paintResponse) {
                listDoorDecorationResponse.getPaintResponses().add(paintResponse);
            }
            if (doorDecorationResponse instanceof SignResponse signResponse) {
                listDoorDecorationResponse.getSignResponses().add(signResponse);
            }
        });

        return listDoorDecorationResponse;
    }
}
