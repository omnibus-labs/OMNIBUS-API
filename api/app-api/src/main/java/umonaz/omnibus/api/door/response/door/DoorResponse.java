package umonaz.omnibus.api.door.response.door;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.api.ad.response.DoorAdResponse;
import umonaz.omnibus.api.doodles.response.DoodlesResponse;
import umonaz.omnibus.api.door.response.door.nested.CurrentHandleResponse;
import umonaz.omnibus.api.door.response.door.nested.CurrentPaintResponse;
import umonaz.omnibus.api.door.response.door.nested.CurrentSignResponse;
import umonaz.omnibus.api.postit.response.PostItSummaryResponse;
import umonaz.omnibus.door.domain.model.Door;

@Builder
@Getter
@RequiredArgsConstructor
public final class DoorResponse {

    private final UUID doorId;

    private final String userId;

    private final String userName;

    private final String userCode;

    private final String profileImageUrl;

    /**
     * 요청한 사용자(뷰어)와 문 주인이 인연인지 여부. 문에 저장된 값이 아니라 보는 사람에 따라 달라진다.
     *
     * <p>수락 완료된 인연만 true 다. 신청 대기(pending)와 내 문은 false 다.
     */
    private final Boolean isInyeon;

    private final CurrentPaintResponse currentPaint;

    private final CurrentHandleResponse currentHandle;

    private final Integer eraserCount;

    @JsonProperty("signs")
    private final List<CurrentSignResponse> currentSigns;

    @JsonProperty("postits")
    private final List<PostItSummaryResponse> postitSummaryResponses;

    @JsonProperty("doodles")
    private final List<DoodlesResponse> doodlesResponses;

    /**
     * 문에 붙어 있는 전단지. 붙은 순서대로 내려간다.
     *
     * <p>Universe(우주맵) 목록에는 담지 않는다. 목록은 문 하나를 작게 그리는 화면이라 전단지가 보이지 않는데,
     * 담으면 페이지 하나당 문 수만큼 조회가 늘어난다.
     */
    @JsonProperty("ads")
    @Builder.Default
    private final List<DoorAdResponse> advertisements = Collections.emptyList();

    public static DoorResponse ofMy(final Door door, final List<DoorAd> doorAds) {
        return DoorResponse.builder()
                .advertisements(toAdResponses(doorAds))
                .doorId(door.getId())
                .userId(door.getUser().getId().toString())
                .userName(door.getUser().getName())
                .userCode(door.getUser().getUserCode())
                .profileImageUrl(profileImageUrl(door))
                // 자기 자신은 인연 목록에 없다. 뷰어와 주인이 같은 응답이라 언제나 false 다.
                .isInyeon(false)
                .eraserCount(door.getEraserCount())
                .currentPaint(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                        && Objects.nonNull(
                                                door.getCurrentDoorDecoration().getCurrentPaintSettings())
                                ? CurrentPaintResponse.of(
                                        door.getCurrentDoorDecoration().getPaint(),
                                        door.getCurrentDoorDecoration().getCurrentPaintSettings())
                                : null)
                .currentHandle(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                        && Objects.nonNull(
                                                door.getCurrentDoorDecoration().getCurrentHandleSettings())
                                ? CurrentHandleResponse.of(
                                        door.getCurrentDoorDecoration().getPaint(),
                                        door.getCurrentDoorDecoration().getHandle(),
                                        door.getCurrentDoorDecoration().getCurrentHandleSettings())
                                : null)
                .currentSigns(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                        && Objects.nonNull(
                                                door.getCurrentDoorDecoration().getSigns())
                                ? CurrentSignResponse.of(
                                        door.getCurrentDoorDecoration().getSigns())
                                : Collections.emptyList())
                .postitSummaryResponses(
                        Objects.nonNull(door.getPostits())
                                ? door.getPostits().stream()
                                        .map(PostItSummaryResponse::of)
                                        .toList()
                                : Collections.emptyList())
                .doodlesResponses(
                        Objects.nonNull(door.getDoodles())
                                ? door.getDoodles().stream()
                                        .map(DoodlesResponse::of)
                                        .toList()
                                : Collections.emptyList())
                .build();
    }

    public static DoorResponse of(final Door door, final List<DoorAd> doorAds, final boolean isInyeon) {
        return baseBuilder(door, isInyeon)
                // 피드 상단이 문 주인의 프로필을 그린다. 없으면 클라이언트가 인연 목록에서 URL 을 다시 찾아야 한다.
                .profileImageUrl(profileImageUrl(door))
                .advertisements(toAdResponses(doorAds))
                .currentHandle(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                        && Objects.nonNull(
                                                door.getCurrentDoorDecoration().getCurrentHandleSettings())
                                ? CurrentHandleResponse.of(
                                        door.getCurrentDoorDecoration().getHandle(),
                                        door.getCurrentDoorDecoration().getCurrentHandleSettings())
                                : null)
                .build();
    }

    /**
     * Universe(우주맵) 목록용 변환 — currentHandle 에서 layout(position/size) 을 제외한다.
     *
     * <p>손잡이는 종류마다 위치·크기가 고정이라 노드마다 동일한 layout 이 중복 전달된다. 클라이언트가 {@code GET /api/doors/decoration} 카탈로그에서 lookup
     * 하도록 id 와 imageUrl 만 내려준다.
     */
    public static DoorResponse ofUniverse(final Door door, final boolean isInyeon) {
        return baseBuilder(door, isInyeon)
                .currentHandle(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                ? CurrentHandleResponse.ofSlim(
                                        door.getCurrentDoorDecoration().getHandle())
                                : null)
                .build();
    }

    /** of() 와 ofUniverse() 의 공통 필드. currentHandle 만 호출부에서 지정한다. */
    private static DoorResponseBuilder baseBuilder(final Door door, final boolean isInyeon) {
        return DoorResponse.builder()
                .doorId(door.getId())
                .userId(door.getUser().getId().toString())
                .userName(door.getUser().getName())
                .userCode(door.getUser().getUserCode())
                .isInyeon(isInyeon)
                .eraserCount(door.getEraserCount())
                .currentPaint(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                        && Objects.nonNull(
                                                door.getCurrentDoorDecoration().getCurrentPaintSettings())
                                ? CurrentPaintResponse.of(
                                        door.getCurrentDoorDecoration().getPaint(),
                                        door.getCurrentDoorDecoration().getCurrentPaintSettings())
                                : null)
                .currentSigns(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                        && Objects.nonNull(
                                                door.getCurrentDoorDecoration().getSigns())
                                ? CurrentSignResponse.of(
                                        door.getCurrentDoorDecoration().getSigns())
                                : Collections.emptyList());
    }

    /**
     * 문 주인의 프로필 이미지 URL.
     *
     * <p>Universe(우주맵) 목록에는 담지 않는다. 목록 조회는 사용자 이미지를 함께 읽지 않아, 담으면 문 하나당 조회가 한 번씩 늘어난다.
     */
    private static String profileImageUrl(final Door door) {
        return Objects.isNull(door.getUser().getImage())
                ? null
                : door.getUser().getImage().getFullURI();
    }

    private static List<DoorAdResponse> toAdResponses(final List<DoorAd> doorAds) {
        return Objects.isNull(doorAds)
                ? Collections.emptyList()
                : doorAds.stream().map(DoorAdResponse::of).toList();
    }
}
