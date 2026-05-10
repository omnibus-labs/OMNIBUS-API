package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

@RequiredArgsConstructor
@Builder
@Getter
public final class ActivePostItResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    private final String doorOwnerId;

    /** 작성자의 사용자 ID */
    private final String senderUserId;

    /** 작성자의 이름 */
    private final String senderUserName;

    /** 작성자의 프로필 이미지 URL (nullable) */
    private final String senderUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String content;

    /** 포스트잇 색상 이름  */
    private final String color;

    /** 문 위에서의 상대 좌표 */
    @JsonProperty("position")
    private final PositionResponse positionResponse;

    /** 가려진 텍스트의 범위 목록 */
    private final List<HiddenRangeForPostItResponse> hiddenRanges;

    /** 생성 일시 */
    private final String createAt;

    public static ActivePostItResponse of(final PostIt postIt) {
        return ActivePostItResponse.builder()
                .postitId(postIt.getId().toString())
                .doorOwnerId(postIt.getOwnerDoor().getId().toString())
                .senderUserId(postIt.getAuthorUser().getId().toString())
                .senderUserName(postIt.getAuthorUser().getName())
                .senderUserProfileImageUrl(
                        Objects.isNull(postIt.getOwnerDoor().getUser().getImage())
                                ? null
                                : postIt.getOwnerDoor().getUser().getImage().getFullURI())
                .content(postIt.getMessage())
                .color(postIt.getColor().getValue())
                .positionResponse(PositionResponse.of(postIt.getPosition()))
                .hiddenRanges(postIt.getHiddenRanges().stream()
                        .map(HiddenRangeForPostItResponse::of)
                        .toList())
                .createAt(
                        Objects.isNull(postIt.getCreatedAt())
                                ? null
                                : postIt.getCreatedAt().toString())
                .build();
    }
}
