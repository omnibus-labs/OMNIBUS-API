package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetUserSettingUseCase")
class GetUserSettingUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private AssetLoader assetLoader;

    @InjectMocks
    private GetUserSettingUseCase getUserSettingUseCase;

    @Test
    @DisplayName("사용 용량은 저장된 컬럼이 아니라 자산 합계로 채운다")
    void execute_appliesAggregatedUsedStorage() {
        UUID userId = UUID.randomUUID();
        given(userLoader.loadById(userId))
                .willReturn(Users.builder().id(userId).usedStorage(0L).build());
        given(assetLoader.sumFileSizeByUploaderId(userId)).willReturn(2_048L);

        Users user = getUserSettingUseCase.execute(userId);

        assertThat(user.getUsedStorage()).isEqualTo(2_048L);
    }

    @Test
    @DisplayName("자산이 없으면 0 이고, 설정이 없는 사용자도 응답이 깨지지 않는다")
    void execute_noAsset_returnsZeroAndDefaultSetting() {
        UUID userId = UUID.randomUUID();
        given(userLoader.loadById(userId)).willReturn(Users.builder().id(userId).build());
        given(assetLoader.sumFileSizeByUploaderId(userId)).willReturn(0L);

        Users user = getUserSettingUseCase.execute(userId);

        assertThat(user.getUsedStorage()).isZero();
        assertThat(user.getSetting()).isNotNull();
    }
}
