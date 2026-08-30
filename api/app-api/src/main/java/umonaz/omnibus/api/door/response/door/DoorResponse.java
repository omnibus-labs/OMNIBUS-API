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
                .profileImageUrl(
                        Objects.isNull(door.getUser().getImage())
                                ? null
                                : door.getUser().getImage().getFullURI())
                .isInyeon(door.getIsInyeon())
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

    public static DoorResponse of(final Door door, final List<DoorAd> doorAds) {
        return baseBuilder(door)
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
    public static DoorResponse ofUniverse(final Door door) {
        return baseBuilder(door)
                .currentHandle(
                        Objects.nonNull(door.getCurrentDoorDecoration())
                                ? CurrentHandleResponse.ofSlim(
                                        door.getCurrentDoorDecoration().getHandle())
                                : null)
                .build();
    }

    /** of() 와 ofUniverse() 의 공통 필드. currentHandle 만 호출부에서 지정한다. */
    private static DoorResponseBuilder baseBuilder(final Door door) {
        return DoorResponse.builder()
                .doorId(door.getId())
                .userId(door.getUser().getId().toString())
                .userName(door.getUser().getName())
                .userCode(door.getUser().getUserCode())
                .isInyeon(door.getIsInyeon())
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

    private static List<DoorAdResponse> toAdResponses(final List<DoorAd> doorAds) {
        return Objects.isNull(doorAds)
                ? Collections.emptyList()
                : doorAds.stream().map(DoorAdResponse::of).toList();
    }
}
