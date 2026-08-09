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
public final class PostItResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    /** 문 소유자 ID */
    private final String doorOwnerId;

    /** 작성자의 사용자 ID */
    private final String senderUserId;

    /** 작성자의 이름 */
    private final String senderUserName;

    /** 작성자의 프로필 이미지 URL (nullable) */
    private final String senderUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String content;

    /** 포스트잇 색상 이름 */
    private final String color;

    /** 작성자가 의도한 공개 범위 (true = 전체 공개, false = 문 주인에게만 공개). 조회 필터에는 아직 반영되지 않는다. */
    private final Boolean visibleToPublic;

    /** 문 위에서의 상대 좌표 */
    @JsonProperty("position")
    private final PositionResponse position;

    /** 가려진 텍스트의 범위 목록 (없으면 빈 배열) */
    private final List<HiddenRangeForPostItResponse> hiddenRanges;

    /** 생성 일시 (ISO 8601) */
    private final String createdAt;

    public static PostItResponse of(final PostIt postIt) {
        return PostItResponse.builder()
                .postitId(postIt.getId().toString())
                .doorOwnerId(postIt.getOwnerDoor().getId().toString())
                .senderUserId(postIt.getAuthorUser().getId().toString())
                .senderUserName(postIt.getAuthorUser().getName())
                .senderUserProfileImageUrl(
                        Objects.isNull(postIt.getAuthorUser().getImage())
                                ? null
                                : postIt.getAuthorUser().getImage().getFullURI())
                .content(postIt.getMessage())
                .color(postIt.getColor().getValue())
                .visibleToPublic(postIt.getVisibleToPublic())
                .position(Objects.nonNull(postIt.getPosition()) ? PositionResponse.of(postIt.getPosition()) : null)
                .hiddenRanges(postIt.getHiddenRanges().stream()
                        .map(HiddenRangeForPostItResponse::of)
                        .toList())
                .createdAt(
                        Objects.nonNull(postIt.getCreatedAt())
                                ? postIt.getCreatedAt().toString()
                                : null)
                .build();
    }
}
