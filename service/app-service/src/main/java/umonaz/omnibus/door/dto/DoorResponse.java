package umonaz.omnibus.door.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.dto.DoorAdResponse;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.dto.PostItSummaryResponse;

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

    private final String doodleImageUrl;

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
                .postitSummaryResponses(onDoorPostIts(door))
                .doodleImageUrl(doodleImageUrl(door))
                .build();
    }

    public static DoorResponse of(final Door door, final List<DoorAd> doorAds, final boolean isInyeon) {
        return baseBuilder(door, isInyeon)
                .profileImageUrl(profileImageUrl(door))
                .doodleImageUrl(doodleImageUrl(door))
                .advertisements(toAdResponses(doorAds))
                .build();
    }

    public static DoorResponse ofUniverse(final Door door, final boolean isInyeon) {
        return baseBuilder(door, isInyeon).build();
    }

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
                                : Collections.emptyList());
    }

    private static String profileImageUrl(final Door door) {
        return Objects.isNull(door.getUser().getImage())
                ? null
                : door.getUser().getImage().getFullURI();
    }

    private static String doodleImageUrl(final Door door) {
        return Objects.isNull(door.getDoodleImage())
                ? null
                : door.getDoodleImage().getFullURI();
    }

    private static List<PostItSummaryResponse> onDoorPostIts(final Door door) {
        return Objects.isNull(door.getPostits())
                ? Collections.emptyList()
                : door.getPostits().stream()
                        .filter(PostIt::isOnDoor)
                        .map(PostItSummaryResponse::of)
                        .toList();
    }

    private static List<DoorAdResponse> toAdResponses(final List<DoorAd> doorAds) {
        return Objects.isNull(doorAds)
                ? Collections.emptyList()
                : doorAds.stream().map(DoorAdResponse::of).toList();
    }
}
