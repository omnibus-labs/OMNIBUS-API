package umonaz.omnibus.api.postits.response;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postits.rdb.entity.Postits;

@RequiredArgsConstructor
@Builder
@Getter
public final class PostitsResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    private final String doorOwnerId;

    /** 작성자의 사용자 ID */
    private final String authorUserId;

    /** 작성자의 이름 */
    private final String authorUserName;

    /** 작성자의 프로필 이미지 URL (nullable) */
    private final String authorUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String message;

    /** 포스트잇 색상 이름  */
    private final String color;

    /** 문 위에서의 상대 좌표 */
    @JsonProperty("position")
    private final PositionResponse positionResponse;

    /** 가려진 텍스트의 범위 목록 */
    private final List<Map<String, Object>> hiddenRanges;

    /** 생성 일시 */
    private final String createAt;

    public static PostitsResponse of(final Postits postits){
        return PostitsResponse.builder()
                              .postitId(postits.getId().toString())
                              .doorOwnerId(postits.getOwnerDoor().getUser().getId().toString())
                              .authorUserId(postits.getAuthorUser().getId().toString())
                              .authorUserName(postits.getAuthorUser().getName().toString())
                              .authorUserProfileImageUrl(Objects.isNull(postits.getOwnerDoor().getUser().getImage())? null : postits.getOwnerDoor().getUser().getImage().getFullURI())
                              .message(postits.getMessage())
                              .color(postits.getColor())
                              .positionResponse(PositionResponse.of(postits.getPosition()))
                              .hiddenRanges(postits.getHiddenRanges())
                              .createAt(postits.getCreatedAt().toString())
                              .build();
    }
}
