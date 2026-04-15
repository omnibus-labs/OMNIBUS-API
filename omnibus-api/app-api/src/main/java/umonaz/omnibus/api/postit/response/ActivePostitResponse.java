package umonaz.omnibus.api.postit.response;

import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;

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
    private final List<HiddenRangeForPostitResponse> hiddenRanges;

    /** 생성 일시 */
    private final String createAt;

    public static ActivePostitResponse of(final Postit postit){
        return ActivePostitResponse.builder()
                                   .postitId(postit.getId().toString())
                                   .doorOwnerId(postit.getOwnerDoor().getUser().getId().toString())
                                   .senderUserId(postit.getAuthorUser().getId().toString())
                                   .senderUserName(postit.getAuthorUser().getName().toString())
                                   .senderUserProfileImageUrl(Objects.isNull(postit.getOwnerDoor().getUser().getImage())? null : postit.getOwnerDoor().getUser().getImage().getFullURI())
                                   .content(postit.getMessage())
                                   .color(postit.getColor().getValue())
                                   .positionResponse(PositionResponse.of(postit.getPosition()))
                                   .hiddenRanges( postit.getHiddenRanges()
                                                            .stream()
                                                            .map( HiddenRangeForPostitResponse::of )
                                                            .toList()
                                                 )
                                   .createAt( Objects.isNull(postit.getCreatedAt()) ? null : postit.getCreatedAt().toString() )
                                   .build();
    }
}
