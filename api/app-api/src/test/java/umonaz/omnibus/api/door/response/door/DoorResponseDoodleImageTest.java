package umonaz.omnibus.api.door.response.door;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("DoorResponse — 낙서는 PNG URL 한 개로 내려간다")
class DoorResponseDoodleImageTest {

    private static final String DOODLE_URL = "http://localhost:8808/api/asset/9f2c1b";

    private static Door doorWith(final Asset doodleImage) {
        return Door.builder()
                .id(UUID.randomUUID())
                .user(Users.builder()
                        .id(UUID.randomUUID())
                        .name("김철수")
                        .userCode("4A90E")
                        .build())
                .doodleImage(doodleImage)
                .eraserCount(3)
                .build();
    }

    private static Asset doodleAsset() {
        return Asset.builder()
                .id(UUID.randomUUID())
                .contentType("image/png")
                .fullURI(DOODLE_URL)
                .build();
    }

    @Test
    @DisplayName("내 문 조회에 낙서 URL 이 실린다")
    void ofMy_낙서_URL_을_싣는다() {
        DoorResponse result = DoorResponse.ofMy(doorWith(doodleAsset()), List.of());

        assertThat(result.getDoodleImageUrl()).isEqualTo(DOODLE_URL);
    }

    @Test
    @DisplayName("문 상세 조회에도 같은 값이 실린다")
    void of_낙서_URL_을_싣는다() {
        DoorResponse result = DoorResponse.of(doorWith(doodleAsset()), List.of(), false);

        assertThat(result.getDoodleImageUrl()).isEqualTo(DOODLE_URL);
    }

    @Test
    @DisplayName("낙서가 없으면 null 이다")
    void 낙서가_없으면_null_이다() {
        assertThat(DoorResponse.ofMy(doorWith(null), List.of()).getDoodleImageUrl())
                .isNull();
        assertThat(DoorResponse.of(doorWith(null), List.of(), false).getDoodleImageUrl())
                .isNull();
    }

    /**
     * Universe(우주맵) 목록은 문 하나를 작게 그리는 화면이라 낙서가 보이지 않는다. 담으면 페이지 하나당 자산 조인이 그만큼 늘어난다 — 프로필
     * 이미지·전단지를 목록에서 빼는 것과 같은 이유다.
     */
    @Test
    @DisplayName("Universe 목록에는 낙서를 담지 않는다")
    void ofUniverse_낙서를_담지_않는다() {
        DoorResponse result = DoorResponse.ofUniverse(doorWith(doodleAsset()), false);

        assertThat(result.getDoodleImageUrl()).isNull();
    }
}
