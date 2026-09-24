package umonaz.omnibus.secrets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.secrets.mapper.SecretsMapper;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 요청에 실린 자산 목록이 비밀에 붙는 이미지의 전부라는 규칙.
 *
 * <p>앞서는 빈 목록을 「안 보냈다」와 같이 다뤘다. 그래서 두 가지가 함께 어긋났다 — 이미지 없이 텍스트만 남기는 저장이 검증에서 400 으로 막혔고(그 제약을
 * 걷어내도 서비스가 빈 목록을 건너뛰었고), 붙어 있던 이미지를 모두 뗀 수정이 조용히 무시됐다.
 *
 * <p>필드를 보내지 않는 것이 부분 수정이고 빈 배열은 「이 목록을 비운다」는 지시다. 문 표지판·방 소품이 앞서 같은 규칙으로 정리됐다.
 */
@DisplayName("SecretService — 비밀에 붙는 이미지의 교체 규칙")
class SecretImageReplacementTest {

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

    private static Asset image(final UUID uploaderId) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(uploaderId)
                .contentType("image/png")
                .build();
    }

    private static SecretsCommand commandWith(final Set<String> assetIds) {
        return SecretsCommand.builder()
                .text("비밀 메모")
                .type(SecretsType.TEXT)
                .positionParam(PositionParam.builder().dx(0.14).dy(0.63).build())
                .assetIds(assetIds)
                .build();
    }

    /** 이미지가 이미 붙어 있는 비밀. 수정 경로의 출발점이다. */
    private Secrets storedSecretWithImage() {
        final Secrets secret = Secrets.builder().id(UUID.randomUUID()).build();
        secret.assignImages(List.of(image(ownerId)));
        given(secretsRepository.findByIdAndUserId(secret.getId(), ownerId)).willReturn(Optional.of(secret));
        return secret;
    }

    @Test
    @DisplayName("이미지 없이 텍스트만 남긴 저장이 통과한다")
    void create_빈_목록도_저장된다() {
        final Secrets secret = secretService.createSecrets(commandWith(Set.of()), owner);

        assertThat(secret.getImages()).isEmpty();
        assertThat(secret.getText()).isEqualTo("비밀 메모");
    }

    @Test
    @DisplayName("빈 목록에는 자산 조회가 나가지 않는다 — 아이디 없는 in () 질의를 만들지 않는다")
    void create_빈_목록은_조회하지_않는다() {
        secretService.createSecrets(commandWith(Set.of()), owner);

        then(assetRepository).should(never()).findByIdIn(anyList());
    }

    @Test
    @DisplayName("자산 필드를 보내지 않은 저장도 통과한다")
    void create_필드가_없어도_저장된다() {
        final Secrets secret = secretService.createSecrets(commandWith(null), owner);

        assertThat(secret.getImages()).isEmpty();
        then(assetRepository).should(never()).findByIdIn(anyList());
    }

    @Test
    @DisplayName("이미지를 모두 뗀 수정이 반영된다")
    void patch_빈_목록은_이미지를_비운다() {
        final Secrets secret = storedSecretWithImage();

        secretService.patchSecrets(secret.getId().toString(), commandWith(Set.of()), ownerId);

        assertThat(secret.getImages()).isEmpty();
        then(assetRepository).should(never()).findByIdIn(anyList());
    }

    @Test
    @DisplayName("자산 필드를 보내지 않은 수정은 붙어 있던 이미지를 그대로 둔다")
    void patch_필드가_없으면_기존_이미지를_유지한다() {
        final Secrets secret = storedSecretWithImage();

        secretService.patchSecrets(secret.getId().toString(), commandWith(null), ownerId);

        assertThat(secret.getImages()).hasSize(1);
        then(assetRepository).should(never()).findByIdIn(anyList());
    }

    @Test
    @DisplayName("이미지를 보낸 수정은 보낸 목록으로 통째로 바꾼다")
    void patch_보낸_목록으로_교체한다() {
        final Secrets secret = storedSecretWithImage();
        final Asset replacement = image(ownerId);
        given(assetRepository.findByIdIn(anyList())).willReturn(List.of(replacement));

        secretService.patchSecrets(
                secret.getId().toString(),
                commandWith(Set.of(replacement.getId().toString())),
                ownerId);

        assertThat(secret.getImages()).containsExactly(replacement);
    }
}
