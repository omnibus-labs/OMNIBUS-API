package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.utils.KstTime;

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

    /**
     * 작성자의 프로필 이미지 URL (nullable)
     *
     * <p>문 주인이 아니라 작성자를 본다. 이름·ID 와 같은 사람을 가리켜야 하는 필드이기도 하고, 목록 조회가 함께 읽어 두는 것도
     * 작성자 프로필이다. 주인 쪽을 보면 {@code open-in-view} 가 꺼진 상태에서 응답을 만들 때 세션이 이미 닫혀 있어,
     * 주인이 프로필을 등록한 문에서만 500 이 난다.
     */
    private final String senderUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String content;

    /** 포스트잇 색상 이름  */
    private final String color;

    /**
     * 공개 범위 (true = 전체 공개, false = 문 주인에게만 공개).
     *
     * <p>단건 조회({@code PostItResponse})에만 있고 목록에는 없었다. My Door 는 목록으로 그리므로 앱이
     * 공개 범위를 알 길이 없어 전부 「전체 공개」로 표시했다. 애초에 비공개인 포스트잇이 목록에 실려 온
     * 시점에서 보는 사람은 문 주인이거나 작성자이고, 두 사람에게는 이 값을 감출 이유가 없다.
     */
    private final Boolean visibleToPublic;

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
                        Objects.isNull(postIt.getAuthorUser().getImage())
                                ? null
                                : postIt.getAuthorUser().getImage().getFullURI())
                .content(postIt.getMessage())
                .color(postIt.getColor().getValue())
                .visibleToPublic(postIt.getVisibleToPublic())
                .positionResponse(PositionResponse.of(postIt.getPosition()))
                .hiddenRanges(postIt.getHiddenRanges().stream()
                        .map(HiddenRangeForPostItResponse::of)
                        .toList())
                .createAt(KstTime.iso(postIt.getCreatedAt()))
                .build();
    }
}
