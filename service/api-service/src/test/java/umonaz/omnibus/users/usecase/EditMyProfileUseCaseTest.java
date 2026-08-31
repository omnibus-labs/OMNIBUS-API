package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("EditMyProfileUseCase")
class EditMyProfileUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private AssetLoader assetLoader;

    @Mock
    private ReleaseAssetService releaseAssetService;

    @InjectMocks
    private EditMyProfileUseCase editMyProfileUseCase;

    private final UUID userId = UUID.randomUUID();

    private Asset imageOf(final UUID uploaderId) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(uploaderId)
                .contentType("image/png")
                .fileName(UUID.randomUUID() + ".png")
                .build();
    }

    private Users userWith(final Asset image) {
        Users user = Users.builder().id(userId).image(image).build();
        given(userLoader.loadWithDoorById(userId)).willReturn(user);
        return user;
    }

    @Test
    @DisplayName("해제하면 이전 이미지를 떼고 회수를 맡긴다")
    void patchProfileImage_remove_releasesPreviousImage() {
        Asset previous = imageOf(userId);
        Users user = userWith(previous);

        Users result = editMyProfileUseCase.patchProfileImage(userId, null);

        assertThat(result.getImage()).isNull();
        then(releaseAssetService).should().execute(previous, userId);
    }

    @Test
    @DisplayName("교체하면 새 이미지를 붙이고 이전 이미지 회수를 맡긴다")
    void patchProfileImage_replace_releasesPreviousImage() {
        Asset previous = imageOf(userId);
        Asset next = imageOf(userId);
        Users user = userWith(previous);
        given(assetLoader.loadById(next.getId())).willReturn(next);

        Users result = editMyProfileUseCase.patchProfileImage(userId, next.getId());

        assertThat(result.getImage()).isEqualTo(next);
        then(releaseAssetService).should().execute(previous, userId);
    }

    @Test
    @DisplayName("연결을 끊은 뒤에 회수를 부른다 — 참조 확인이 방금 뗀 자산을 사용 중으로 보지 않게")
    void patchProfileImage_detachesBeforeRelease() {
        Asset previous = imageOf(userId);
        Users user = userWith(previous);

        editMyProfileUseCase.patchProfileImage(userId, null);

        InOrder inOrder = Mockito.inOrder(releaseAssetService);
        inOrder.verify(releaseAssetService).execute(previous, userId);
        assertThat(user.getImage()).isNull();
    }

    @Test
    @DisplayName("이미지가 없던 사용자도 회수 경로를 그대로 지난다 — 판단은 회수 서비스가 한다")
    void patchProfileImage_noPreviousImage_stillDelegates() {
        userWith(null);

        editMyProfileUseCase.patchProfileImage(userId, null);

        then(releaseAssetService).should().execute(null, userId);
    }

    @Test
    @DisplayName("남의 에셋을 연결하려 하면 이전 이미지를 건드리지 않는다")
    void patchProfileImage_notOwned_keepsPreviousImage() {
        Asset previous = imageOf(userId);
        Asset others = imageOf(UUID.randomUUID());
        Users user = userWith(previous);
        given(assetLoader.loadById(others.getId())).willReturn(others);

        assertThatThrownBy(() -> editMyProfileUseCase.patchProfileImage(userId, others.getId()))
                .isInstanceOf(AssetNotOwnedException.class);

        assertThat(user.getImage()).isEqualTo(previous);
        then(releaseAssetService).should(never()).execute(previous, userId);
    }
}
