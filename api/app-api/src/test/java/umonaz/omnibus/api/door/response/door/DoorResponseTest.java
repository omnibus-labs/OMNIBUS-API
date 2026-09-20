package umonaz.omnibus.api.door.response.door;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.api.ad.response.DoorAdResponse;
import umonaz.omnibus.api.postit.response.PostItSummaryResponse;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.constant.Status;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("DoorResponse")
class DoorResponseTest {

    private static final Map<String, Object> HANDLE_LAYOUT =
            Map.of("position", Map.of("dx", 0.78, "dy", 0.42), "size", Map.of("width", 0.12));

    @Nested
    @DisplayName("ofUniverse — Universe 목록용")
    class OfUniverse {

        @Test
        @DisplayName("currentHandle 에 문 주인이 저장한 layout 을 그대로 싣는다")
        void ofUniverse_currentHandle_저장된_layout() {
            UUID handleId = UUID.randomUUID();
            Door door = door_생성(handleId, "http://handle.png");

            DoorResponse result = DoorResponse.ofUniverse(door, false);

            assertThat(result.getCurrentHandle().getId()).isEqualTo(handleId.toString());
            assertThat(result.getCurrentHandle().getImageUrl()).isEqualTo("http://handle.png");
            assertThat(result.getCurrentHandle().getSettings()).isEqualTo(HANDLE_LAYOUT);
        }

        @Test
        @DisplayName("손잡이 이미지는 페인트 색에 맞는 variant 로 내려간다")
        void ofUniverse_손잡이_이미지는_페인트_색에_맞춘다() {
            Door door = door_생성_with_paint(UUID.randomUUID(), "http://handle.png", "purple");

            DoorResponse result = DoorResponse.ofUniverse(door, false);

            assertThat(result.getCurrentHandle().getImageUrl()).isEqualTo("http://handle_purple.png");
        }

        @Test
        @DisplayName("프로필·전단지를 뺀 나머지 필드는 of()와 동일하다")
        void ofUniverse_나머지_필드는_of와_동일() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            DoorResponse universe = DoorResponse.ofUniverse(door, false);
            DoorResponse full = DoorResponse.of(door, List.of(), false);

            assertThat(universe.getDoorId()).isEqualTo(full.getDoorId());
            assertThat(universe.getUserId()).isEqualTo(full.getUserId());
            assertThat(universe.getUserName()).isEqualTo(full.getUserName());
            assertThat(universe.getUserCode()).isEqualTo(full.getUserCode());
            assertThat(universe.getIsInyeon()).isEqualTo(full.getIsInyeon());
            assertThat(universe.getEraserCount()).isEqualTo(full.getEraserCount());
            assertThat(universe.getCurrentPaint()).isEqualTo(full.getCurrentPaint());
            assertThat(universe.getCurrentSigns()).isEqualTo(full.getCurrentSigns());
            assertThat(universe.getCurrentHandle().getSettings())
                    .isEqualTo(full.getCurrentHandle().getSettings());
        }

        @Test
        @DisplayName("currentDoorDecoration이 없으면 currentHandle은 null이다")
        void ofUniverse_decoration_없으면_currentHandle_null() {
            Door door = door_생성_without_decoration();

            DoorResponse result = DoorResponse.ofUniverse(door, false);

            assertThat(result.getCurrentHandle()).isNull();
            assertThat(result.getCurrentSigns()).isEmpty();
        }
    }

    @Nested
    @DisplayName("of — 기존 full 변환 (회귀 방지)")
    class Of {

        @Test
        @DisplayName("currentHandle에 layout을 그대로 유지한다")
        void of_currentHandle_layout_유지() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            DoorResponse result = DoorResponse.of(door, List.of(), false);

            assertThat(result.getCurrentHandle().getSettings()).containsAllEntriesOf(HANDLE_LAYOUT);
        }
    }

    @Nested
    @DisplayName("isInyeon — 뷰어 기준 인연 여부")
    class IsInyeon {

        @Test
        @DisplayName("문에 저장된 값이 아니라 호출부가 판단한 값을 내려준다")
        void isInyeon_호출부_판단값을_내린다() {
            Door door = door_기본();

            assertThat(DoorResponse.of(door, List.of(), true).getIsInyeon()).isTrue();
            assertThat(DoorResponse.of(door, List.of(), false).getIsInyeon()).isFalse();
        }

        @Test
        @DisplayName("Universe 목록도 같은 기준으로 내려준다")
        void isInyeon_universe도_동일() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            assertThat(DoorResponse.ofUniverse(door, true).getIsInyeon()).isTrue();
            assertThat(DoorResponse.ofUniverse(door, false).getIsInyeon()).isFalse();
        }

        @Test
        @DisplayName("내 문은 언제나 false — 자기 자신은 인연 목록에 없다")
        void isInyeon_내문은_false() {
            assertThat(DoorResponse.ofMy(door_기본(), List.of()).getIsInyeon()).isFalse();
        }
    }

    @Nested
    @DisplayName("ofMy — 내 도어")
    class OfMy {

        @Test
        @DisplayName("프로필 이미지 URL을 내려준다")
        void ofMy_프로필_이미지_URL_매핑() {
            Door door = door_기본();
            Asset profile = mock(Asset.class);
            when(profile.getFullURI()).thenReturn("https://cdn.example.com/api/asset/abc123");
            when(door.getUser().getImage()).thenReturn(profile);

            DoorResponse result = DoorResponse.ofMy(door, List.of());

            assertThat(result.getProfileImageUrl()).isEqualTo("https://cdn.example.com/api/asset/abc123");
        }

        @Test
        @DisplayName("프로필 이미지가 없으면 null이다")
        void ofMy_프로필_이미지_없으면_null() {
            Door door = door_기본();

            DoorResponse result = DoorResponse.ofMy(door, List.of());

            assertThat(result.getProfileImageUrl()).isNull();
        }

        @Test
        @DisplayName("GET /api/users/me 와 같은 값을 내려준다")
        void ofMy_프로필_API와_동일한_값() {
            Door door = door_기본();
            Asset profile = mock(Asset.class);
            when(profile.getFullURI()).thenReturn("https://cdn.example.com/api/asset/abc123");
            when(door.getUser().getImage()).thenReturn(profile);

            assertThat(DoorResponse.ofMy(door, List.of()).getProfileImageUrl())
                    .isEqualTo(door.getUser().getImage().getFullURI());
        }
    }

    @Nested
    @DisplayName("profileImageUrl — 문 주인 프로필")
    class ProfileImageUrl {

        @Test
        @DisplayName("남의 문 조회도 내 문과 같은 URL 을 내려준다")
        void of_프로필_이미지_URL_매핑() {
            Door door = door_기본();
            Asset profile = mock(Asset.class);
            when(profile.getFullURI()).thenReturn("https://cdn.example.com/api/asset/abc123");
            when(door.getUser().getImage()).thenReturn(profile);

            assertThat(DoorResponse.of(door, List.of(), false).getProfileImageUrl())
                    .isEqualTo(DoorResponse.ofMy(door, List.of()).getProfileImageUrl());
        }

        @Test
        @DisplayName("프로필 이미지가 없으면 null 이다")
        void of_프로필_이미지_없으면_null() {
            assertThat(DoorResponse.of(door_기본(), List.of(), false).getProfileImageUrl())
                    .isNull();
        }

        @Test
        @DisplayName("Universe 목록에는 담지 않는다 — 목록 조회가 사용자 이미지를 읽지 않는다")
        void ofUniverse_프로필_제외() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            assertThat(DoorResponse.ofUniverse(door, false).getProfileImageUrl())
                    .isNull();
        }
    }

    @Nested
    @DisplayName("postits — 문 표면에 붙은 포스트잇")
    class PostIts {

        @Test
        @DisplayName("보관함으로 옮긴 포스트잇은 문에 싣지 않는다")
        void ofMy_보관함_제외() {
            PostIt onDoor = postIt(Status.ACTIVE, 0.3, 0.4);
            Door door = door_with_postits(onDoor, postIt(Status.ARCHIVED, 0.8, 0.9));

            DoorResponse result = DoorResponse.ofMy(door, List.of());

            assertThat(result.getPostitSummaryResponses())
                    .extracting(PostItSummaryResponse::getPostitId)
                    .containsExactly(onDoor.getId().toString());
        }

        @Test
        @DisplayName("문에 붙은 포스트잇은 좌표·색을 그대로 싣는다")
        void ofMy_active_는_좌표와_색을_유지() {
            Door door = door_with_postits(postIt(Status.ACTIVE, 0.3, 0.4));

            PostItSummaryResponse summary = DoorResponse.ofMy(door, List.of())
                    .getPostitSummaryResponses()
                    .get(0);

            assertThat(summary.getColor()).isEqualTo("yellow");
            assertThat(summary.getPositionResponse().getDx()).isEqualTo(0.3);
            assertThat(summary.getPositionResponse().getDy()).isEqualTo(0.4);
        }

        @Test
        @DisplayName("전부 보관했으면 빈 배열이다 — null 을 내리지 않는다")
        void ofMy_전부_보관했으면_빈배열() {
            Door door = door_with_postits(postIt(Status.ARCHIVED, 0.1, 0.2));

            assertThat(DoorResponse.ofMy(door, List.of()).getPostitSummaryResponses())
                    .isEmpty();
        }

        @Test
        @DisplayName("포스트잇 연관이 비어 있어도 빈 배열이다")
        void ofMy_연관이_null_이면_빈배열() {
            Door door = door_기본();
            when(door.getPostits()).thenReturn(null);

            assertThat(DoorResponse.ofMy(door, List.of()).getPostitSummaryResponses())
                    .isEmpty();
        }

        @Test
        @DisplayName("남의 문·Universe 목록에는 담지 않는다 — 비공개 포스트잇이 섞여 있다")
        void of_와_ofUniverse_는_postits_를_담지_않는다() {
            Door door = door_with_postits(postIt(Status.ACTIVE, 0.3, 0.4));

            assertThat(DoorResponse.of(door, List.of(), false).getPostitSummaryResponses())
                    .isNull();
            assertThat(DoorResponse.ofUniverse(door, false).getPostitSummaryResponses())
                    .isNull();
        }

        private Door door_with_postits(final PostIt... postIts) {
            Door door = door_기본();
            when(door.getPostits()).thenReturn(Set.of(postIts));
            return door;
        }

        private PostIt postIt(final Status status, final double dx, final double dy) {
            return PostIt.builder()
                    .id(UUID.randomUUID())
                    .status(status)
                    .color(Color.YELLOW)
                    .position(Position.builder().dx(dx).dy(dy).build())
                    .build();
        }
    }

    @Nested
    @DisplayName("ads — 문에 붙은 전단지")
    class Ads {

        @Test
        @DisplayName("내 문과 남의 문 모두 같은 좌표·이미지로 내려준다")
        void ads_내문과_남의문이_같다() {
            Door door = door_기본();
            List<DoorAd> doorAds = List.of(doorAd(0.35, 0.42));

            DoorResponse my = DoorResponse.ofMy(door, doorAds);
            DoorResponse other = DoorResponse.of(door, doorAds, false);

            assertThat(my.getAdvertisements()).hasSize(1);
            assertThat(other.getAdvertisements()).hasSize(1);

            DoorAdResponse ad = my.getAdvertisements().get(0);
            assertThat(ad.getImageUrl()).isEqualTo("https://cdn.example.com/api/asset/flyer");
            assertThat(ad.getLinkUrl()).isNull();
            assertThat(ad.getPosition().getDx()).isEqualTo(0.35);
            assertThat(ad.getPosition().getDy()).isEqualTo(0.42);
            assertThat(ad.getAttachedAt()).isNotNull();
            assertThat(other.getAdvertisements().get(0).getDoorAdId()).isEqualTo(ad.getDoorAdId());
        }

        @Test
        @DisplayName("전단지가 없으면 빈 배열이다 — null 을 내리지 않는다")
        void ads_없으면_빈배열() {
            Door door = door_기본();

            assertThat(DoorResponse.ofMy(door, List.of()).getAdvertisements()).isEmpty();
            assertThat(DoorResponse.of(door, null, false).getAdvertisements()).isEmpty();
        }

        @Test
        @DisplayName("Universe 목록에는 전단지를 담지 않는다 — 작게 그리는 화면이라 보이지 않는다")
        void ads_universe_제외() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            assertThat(DoorResponse.ofUniverse(door, false).getAdvertisements()).isEmpty();
        }

        private DoorAd doorAd(final double dx, final double dy) {
            Asset flyerImage = mock(Asset.class);
            when(flyerImage.getFullURI()).thenReturn("https://cdn.example.com/api/asset/flyer");

            AdImage adImage =
                    AdImage.builder().id(UUID.randomUUID()).image(flyerImage).build();

            return DoorAd.builder()
                    .id(UUID.randomUUID())
                    .adImage(adImage)
                    .position(AdPosition.of(dx, dy))
                    .attachedAt(LocalDateTime.of(2026, 8, 30, 8, 0))
                    .build();
        }
    }

    private Door door_생성(UUID handleId, String imageUrl) {
        Asset image = mock(Asset.class);
        when(image.getFullURI()).thenReturn(imageUrl);

        Handle handle = mock(Handle.class);
        when(handle.getId()).thenReturn(handleId);
        when(handle.getImage()).thenReturn(image);

        CurrentDoorDecoration decoration = mock(CurrentDoorDecoration.class);
        when(decoration.getHandle()).thenReturn(handle);
        when(decoration.getCurrentHandleSettings())
                .thenReturn(
                        CurrentHandleSetting.builder().settings(HANDLE_LAYOUT).build());

        Door door = door_기본();
        when(door.getCurrentDoorDecoration()).thenReturn(decoration);
        return door;
    }

    /** 페인트를 칠한 문. 손잡이는 그 색에 맞는 variant 를 하나 갖는다. */
    private Door door_생성_with_paint(UUID handleId, String imageUrl, String handleColorName) {
        Asset variantImage = mock(Asset.class);
        when(variantImage.getFullURI()).thenReturn("http://handle_" + handleColorName + ".png");

        HandleVariant variant = mock(HandleVariant.class);
        when(variant.getSlot()).thenReturn(handleColorName);
        when(variant.getImage()).thenReturn(variantImage);

        Asset image = mock(Asset.class);
        when(image.getFullURI()).thenReturn(imageUrl);

        Handle handle = mock(Handle.class);
        when(handle.getId()).thenReturn(handleId);
        when(handle.getImage()).thenReturn(image);
        when(handle.getVariants()).thenReturn(Set.of(variant));

        Paint paint = mock(Paint.class);
        when(paint.getHandleColorName()).thenReturn(handleColorName);

        CurrentDoorDecoration decoration = mock(CurrentDoorDecoration.class);
        when(decoration.getHandle()).thenReturn(handle);
        when(decoration.getPaint()).thenReturn(paint);
        when(decoration.getCurrentHandleSettings())
                .thenReturn(
                        CurrentHandleSetting.builder().settings(HANDLE_LAYOUT).build());

        Door door = door_기본();
        when(door.getCurrentDoorDecoration()).thenReturn(decoration);
        return door;
    }

    private Door door_생성_without_decoration() {
        Door door = door_기본();
        when(door.getCurrentDoorDecoration()).thenReturn(null);
        return door;
    }

    private Door door_기본() {
        Users user = mock(Users.class);
        when(user.getId()).thenReturn(UUID.randomUUID());
        when(user.getName()).thenReturn("홍길동");
        when(user.getUserCode()).thenReturn("ABC123");

        Door door = mock(Door.class);
        when(door.getId()).thenReturn(UUID.randomUUID());
        when(door.getUser()).thenReturn(user);
        when(door.getEraserCount()).thenReturn(3);
        return door;
    }
}
