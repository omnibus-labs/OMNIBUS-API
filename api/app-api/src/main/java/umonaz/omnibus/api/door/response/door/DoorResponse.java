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
import umonaz.omnibus.api.door.response.door.nested.CurrentHandleResponse;
import umonaz.omnibus.api.door.response.door.nested.CurrentPaintResponse;
import umonaz.omnibus.api.door.response.door.nested.CurrentSignResponse;
import umonaz.omnibus.api.postit.response.PostItSummaryResponse;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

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

    /**
     * 문 표면에 붙어 있는 포스트잇. 보관함(ARCHIVED)으로 옮긴 것은 빠진다.
     *
     * <p>앱은 이 배열 그대로 문 마커를 그린다. 보관한 포스트잇까지 실으면 앱을 다시 켤 때마다 축소된 문에
     * 보관 포스트잇이 되살아나고, 문을 확대해 {@code GET /api/postIt/by-user/{doorId}} 로 다시 맞출
     * 때까지 남는다. 같은 문을 두 API 가 다르게 그리던 원인이다.
     *
     * <p>보관함 목록은 여기 담지 않는다. {@code GET /api/postIt/by-user/{doorId}} 의 {@code archived}
     * 가 이미 본문·작성자까지 내려주는데, 문을 그리는 데 쓰지 않을 목록을 문 응답에 한 벌 더 실으면
     * 보관한 수만큼 응답만 커진다.
     *
     * <p>남의 문 조회({@link #of})와 Universe 목록({@link #ofUniverse})에는 아예 담지 않는다({@code null}).
     * 문에 붙은 포스트잇 중에는 「문 주인에게만 공개」인 것이 섞여 있어, 뷰어를 모르는 이 변환에서 그대로
     * 실으면 비공개 포스트잇의 존재와 자리가 드러난다. 그쪽은 뷰어 기준 필터가 걸린
     * {@code GET /api/postIt/by-user/{doorId}} 로 그린다.
     */
    @JsonProperty("postits")
    private final List<PostItSummaryResponse> postitSummaryResponses;

    /**
     * 문에 붙은 낙서 PNG 의 URL. 낙서가 없으면 null 이다.
     *
     * <p>예전에는 스트로크 배열({@code doodles[]})을 내려보냈다. 지우개가 「투명 스트로크를 하나 더
     * 얹는」 것으로 표현되던 구조라 지울수록 응답이 커졌고, 클라이언트가 매번 전부 다시 그려야 했다.
     * 지금은 합성이 끝난 PNG 한 장을 문 위에 얹는다.
     *
     * <p>Universe(우주맵) 목록에는 담지 않는다. 문 하나를 작게 그리는 화면이라 낙서가 보이지 않는데,
     * 담으면 페이지 하나당 자산 조인이 그만큼 늘어난다. 프로필 이미지·전단지와 같은 이유다.
     */
    private final String doodleImageUrl;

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
                .postitSummaryResponses(onDoorPostIts(door))
                .doodleImageUrl(doodleImageUrl(door))
                .build();
    }

    public static DoorResponse of(final Door door, final List<DoorAd> doorAds, final boolean isInyeon) {
        return baseBuilder(door, isInyeon)
                // 피드 상단이 문 주인의 프로필을 그린다. 없으면 클라이언트가 인연 목록에서 URL 을 다시 찾아야 한다.
                .profileImageUrl(profileImageUrl(door))
                .doodleImageUrl(doodleImageUrl(door))
                .advertisements(toAdResponses(doorAds))
                .build();
    }

    /**
     * Universe(우주맵) 목록용 변환 — 프로필과 전단지만 뺀 나머지는 문 상세와 같다.
     *
     * <p>손잡이 layout(position/size) 은 문 주인이 옮길 수 있어 카탈로그 좌표와 갈린다. 목록에서도 My Door 와 같은 문을 그려야 하므로 저장된 layout 을 그대로
     * 싣는다. 노드당 늘어나는 양은 실수 몇 개라 카탈로그 lookup 으로 아끼는 값보다 잘못 그리는 비용이 크다.
     */
    public static DoorResponse ofUniverse(final Door door, final boolean isInyeon) {
        return baseBuilder(door, isInyeon).build();
    }

    /**
     * of() 와 ofUniverse() 의 공통 필드.
     *
     * <p>손잡이 이미지는 페인트의 {@code handleColorName} 에 맞는 variant 를 고른다. 문 주인이 칠한 색과 손잡이 색이 어긋나면 미리보기가
     * My Door 와 다른 문을 그린다. 맞는 variant 가 없으면 손잡이 기본 이미지로 돌아간다.
     */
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

    /**
     * 문에 붙은 낙서 PNG 의 URL.
     *
     * <p>URL 은 자산이 들고 있다. 문에 복제해 두면 자산이 회수된 뒤에도 깨진 이미지를 가리킨다.
     */
    private static String doodleImageUrl(final Door door) {
        return Objects.isNull(door.getDoodleImage())
                ? null
                : door.getDoodleImage().getFullURI();
    }

    /**
     * 문 표면에 그릴 포스트잇. 보관함으로 옮긴 것은 뺀다.
     *
     * <p>거르는 자리를 조회 쿼리가 아니라 응답 변환에 둔 것은 {@code Door.postits} 가 양방향 연관이기
     * 때문이다. {@code left join fetch} 에 상태 조건을 붙이면 영속성 컨텍스트에 실린 문이 일부만 채워진
     * 컬렉션을 들고 있게 되어, 같은 트랜잭션에서 그 문을 거쳐 포스트잇을 보는 다른 경로가 보관한 것을
     * 「없는 것」으로 본다. 한 문에 붙는 포스트잇은 문 하나를 그릴 만큼의 양이라 더 읽는 비용도 작다.
     */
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
