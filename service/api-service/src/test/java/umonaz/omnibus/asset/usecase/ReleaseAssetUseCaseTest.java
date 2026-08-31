package umonaz.omnibus.asset.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.event.DeleteImageEvent;
import umonaz.omnibus.event.common.Event;
import umonaz.omnibus.event.publisher.EventPublisher;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReleaseAssetUseCase")
class ReleaseAssetUseCaseTest {

    @Mock
    private AssetLoader assetLoader;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private ReleaseAssetUseCase releaseAssetUseCase;

    private final UUID ownerId = UUID.randomUUID();

    private Asset assetOf(final UUID uploaderId) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(uploaderId)
                .fileName("6f1c7d40-profile.png")
                .contentType("image/png")
                .fileSize(1_024L)
                .build();
    }

    @Test
    @DisplayName("참조가 남지 않은 자산은 회수 표시하고 삭제 이벤트를 발행한다")
    void execute_unreferenced_softDeletesAndPublishes() {
        Asset asset = assetOf(ownerId);
        given(assetLoader.isReferenced(asset.getId())).willReturn(false);

        releaseAssetUseCase.execute(asset, ownerId);

        assertThat(asset.isDeleted()).isTrue();

        ArgumentCaptor<Event> published = ArgumentCaptor.forClass(Event.class);
        then(eventPublisher).should().publish(published.capture());
        assertThat(published.getValue())
                .isInstanceOf(DeleteImageEvent.class)
                .extracting(event -> ((DeleteImageEvent) event).fileName())
                .isEqualTo("6f1c7d40-profile.png");
    }

    @Test
    @DisplayName("타임라인·비밀 등에서 아직 쓰는 자산은 남겨 둔다")
    void execute_stillReferenced_keepsAsset() {
        Asset asset = assetOf(ownerId);
        given(assetLoader.isReferenced(asset.getId())).willReturn(true);

        releaseAssetUseCase.execute(asset, ownerId);

        assertThat(asset.isDeleted()).isFalse();
        then(eventPublisher).should(never()).publish(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("업로더가 없는 공용 자산은 참조를 확인하지도 않고 그냥 둔다")
    void execute_serviceAsset_isNeverTouched() {
        Asset asset = assetOf(null);

        releaseAssetUseCase.execute(asset, ownerId);

        assertThat(asset.isDeleted()).isFalse();
        then(assetLoader).shouldHaveNoInteractions();
        then(eventPublisher).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("남이 올린 자산은 회수하지 않는다")
    void execute_othersAsset_isNeverTouched() {
        Asset asset = assetOf(UUID.randomUUID());

        releaseAssetUseCase.execute(asset, ownerId);

        assertThat(asset.isDeleted()).isFalse();
        then(assetLoader).shouldHaveNoInteractions();
        then(eventPublisher).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("이미 회수된 자산은 삭제 이벤트를 다시 발행하지 않는다")
    void execute_alreadyDeleted_doesNotPublishTwice() {
        Asset asset = assetOf(ownerId);
        asset.delete();

        releaseAssetUseCase.execute(asset, ownerId);

        then(assetLoader).shouldHaveNoInteractions();
        then(eventPublisher).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("끊을 이미지가 없었으면 아무 일도 하지 않는다")
    void execute_nullAsset_doesNothing() {
        releaseAssetUseCase.execute(null, ownerId);

        then(assetLoader).shouldHaveNoInteractions();
        then(eventPublisher).shouldHaveNoInteractions();
    }
}
