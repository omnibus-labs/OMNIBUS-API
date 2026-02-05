package umonaz.omnibus.api.postits.response;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postits.domain.model.entity.Postit;

@RequiredArgsConstructor
@Builder
@Getter
public final class ActivePostitResponse {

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
    private final List<Map<String, Object>> hiddenRanges;

    /** 생성 일시 */
    private final String createAt;

    public static ActivePostitResponse of(final Postit postits){
        return ActivePostitResponse.builder()
                                   .postitId(postits.getId().toString())
                                   .doorOwnerId(postits.getOwnerDoor().getUser().getId().toString())
                                   .senderUserId(postits.getAuthorUser().getId().toString())
                                   .senderUserName(postits.getAuthorUser().getName().toString())
                                   .senderUserProfileImageUrl(Objects.isNull(postits.getOwnerDoor().getUser().getImage())? null : postits.getOwnerDoor().getUser().getImage().getFullURI())
                                   .content(postits.getMessage())
                                   .color(postits.getColor())
                                   .positionResponse(PositionResponse.of(postits.getPosition()))
                                   .hiddenRanges(postits.getHiddenRanges())
                                   .createAt(postits.getCreatedAt().toString())
                                   .build();
    }
}
