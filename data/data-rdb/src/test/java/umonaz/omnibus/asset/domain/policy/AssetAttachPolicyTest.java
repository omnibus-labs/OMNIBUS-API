package umonaz.omnibus.asset.domain.policy;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;

/**
 * 자산을 자기 글에 붙일 수 있는지 판정하는 규칙.
 *
 * <p>같은 규칙이 비밀 저장에는 있고 이야기 저장에는 없었다. 사본이 갈라지면 한쪽만 열리므로 한 곳으로 모았고, 그 한 곳을 여기서 못 박는다.
 */
@DisplayName("AssetAttachPolicy — 자산을 붙일 수 있는지 판정")
class AssetAttachPolicyTest {

    private static final UUID OWNER = UUID.randomUUID();

    private static Asset asset(final UUID uploaderId, final String contentType) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(uploaderId)
                .contentType(contentType)
                .build();
    }

    @Test
    @DisplayName("본인이 올린 이미지는 통과한다")
    void 본인_이미지는_통과한다() {
        final List<Asset> assets = List.of(asset(OWNER, "image/png"), asset(OWNER, "image/jpeg"));

        assertThatCode(() -> AssetAttachPolicy.validateOwnedImages(assets, OWNER))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("남이 올린 자산은 거절한다")
    void 남의_자산은_거절한다() {
        final List<Asset> assets = List.of(asset(UUID.randomUUID(), "image/png"));

        assertThatThrownBy(() -> AssetAttachPolicy.validateOwnedImages(assets, OWNER))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("업로더가 없는 공용 자산도 거절한다")
    void 공용_자산은_거절한다() {
        final List<Asset> assets = List.of(asset(null, "image/png"));

        assertThatThrownBy(() -> AssetAttachPolicy.validateOwnedImages(assets, OWNER))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("본인 자산이어도 이미지가 아니면 거절한다")
    void 이미지가_아니면_거절한다() {
        final List<Asset> assets = List.of(asset(OWNER, "text/html"));

        assertThatThrownBy(() -> AssetAttachPolicy.validateOwnedImages(assets, OWNER))
                .isInstanceOf(AssetNotImageException.class);
    }

    /** 부분 성공을 두면 「일부만 붙은 저장」이 사용자에게 성공으로 보인다. */
    @Test
    @DisplayName("여럿 중 하나라도 어긋나면 통째로 거절한다")
    void 하나라도_어긋나면_거절한다() {
        final List<Asset> assets = List.of(asset(OWNER, "image/png"), asset(UUID.randomUUID(), "image/png"));

        assertThatThrownBy(() -> AssetAttachPolicy.validateOwnedImages(assets, OWNER))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("빈 목록은 통과하고 빈 목록을 돌려준다")
    void 빈_목록은_통과한다() {
        assertThatCode(() -> AssetAttachPolicy.validateOwnedImages(List.of(), OWNER))
                .doesNotThrowAnyException();
    }
}
