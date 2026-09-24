package umonaz.omnibus.secrets;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.secrets.mapper.SecretsMapper;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 비밀에 붙일 자산의 소유권 검증.
 *
 * <p>앞서는 요청에 실린 자산 id 를 그대로 조회해 붙였다. 자산 id 만 알면 남이 올린 파일을 자기 비밀에 매달 수 있었고, 그 비밀을 열람하는 경로로 남의
 * 이미지가 새어 나갔다.
 */
@DisplayName("SecretService — 비밀에 붙일 자산의 소유권")
class SecretServiceAssetOwnershipTest {

    private SecretsRepository secretsRepository;
    private AssetRepository assetRepository;
    private SecretService secretService;

    private UUID ownerId;
    private Users owner;

    @BeforeEach
    void setUp() {
        secretsRepository = mock(SecretsRepository.class);
        assetRepository = mock(AssetRepository.class);
        secretService = new SecretService(secretsRepository, assetRepository, mock(SecretsMapper.class));

        ownerId = UUID.randomUUID();
        owner = Users.builder().id(ownerId).build();
    }

    private static Asset asset(final UUID uploaderId, final String contentType) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(uploaderId)
                .contentType(contentType)
                .build();
    }

    private static SecretsCommand commandWith(final Set<String> assetIds) {
        return SecretsCommand.builder()
                .text("비밀")
                .type(SecretsType.TEXT)
                .positionParam(PositionParam.builder().dx(0.5).dy(0.5).build())
                .assetIds(assetIds)
                .build();
    }

    @Test
    @DisplayName("본인이 올린 이미지는 붙는다")
    void ownImage_isAttached() {
        given(assetRepository.findByIdIn(anyList())).willReturn(List.of(asset(ownerId, "image/png")));

        assertThatCode(() -> secretService.createSecrets(
                        commandWith(Set.of(UUID.randomUUID().toString())), owner))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("남이 올린 자산은 붙이지 못한다")
    void othersAsset_isRejected() {
        given(assetRepository.findByIdIn(anyList())).willReturn(List.of(asset(UUID.randomUUID(), "image/png")));

        assertThatThrownBy(() -> secretService.createSecrets(
                        commandWith(Set.of(UUID.randomUUID().toString())), owner))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("업로더가 없는 공용 자산도 붙이지 못한다")
    void publicAsset_isRejected() {
        given(assetRepository.findByIdIn(anyList())).willReturn(List.of(asset(null, "image/png")));

        assertThatThrownBy(() -> secretService.createSecrets(
                        commandWith(Set.of(UUID.randomUUID().toString())), owner))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("본인 자산이어도 이미지가 아니면 붙이지 못한다")
    void ownNonImage_isRejected() {
        given(assetRepository.findByIdIn(anyList())).willReturn(List.of(asset(ownerId, "text/html")));

        assertThatThrownBy(() -> secretService.createSecrets(
                        commandWith(Set.of(UUID.randomUUID().toString())), owner))
                .isInstanceOf(AssetNotImageException.class);
    }

    @Test
    @DisplayName("여럿 중 하나라도 남의 것이면 통째로 거절한다")
    void mixedOwnership_isRejected() {
        given(assetRepository.findByIdIn(anyList()))
                .willReturn(List.of(asset(ownerId, "image/png"), asset(UUID.randomUUID(), "image/png")));

        assertThatThrownBy(() -> secretService.createSecrets(
                        commandWith(Set.of(
                                UUID.randomUUID().toString(), UUID.randomUUID().toString())),
                        owner))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("자산을 붙이지 않는 요청은 조회하지 않는다")
    void noAssetIds_skipsLookup() {
        assertThatCode(() -> secretService.createSecrets(commandWith(Set.of()), owner))
                .doesNotThrowAnyException();
    }
}
