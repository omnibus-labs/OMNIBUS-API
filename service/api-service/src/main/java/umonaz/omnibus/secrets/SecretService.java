package umonaz.omnibus.secrets;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.secrets.exception.SecretNotFoundException;
import umonaz.omnibus.secrets.mapper.SecretsMapper;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

@Service
@RequiredArgsConstructor
public class SecretService {

    private final SecretsRepository secretsRepository;
    private final AssetRepository assetRepository;
    private final SecretsMapper secretsMapper;

    @Transactional(readOnly = true)
    public List<Secrets> findSecrets(final UUID userId) {
        return secretsRepository.findAllByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Secrets findSecrets(final String id, final UUID userId) {
        return secretsRepository
                .findByIdAndUserId(UUID.fromString(id), userId)
                .orElseThrow(SecretNotFoundException::new);
    }

    @Transactional
    public Secrets createSecrets(final SecretsCommand secretsRequest, final Users user) {

        Secrets secret = secretsRequest.toEntity();
        secret.assignUser(user);
        secretsRepository.save(secret);

        attachImages(secret, secretsRequest.assetIds(), user.getId());

        return secret;
    }

    @Transactional
    public Secrets patchSecrets(final String id, final SecretsCommand secretsRequest, final UUID userId) {
        Secrets secret = findSecrets(id, userId);
        secretsMapper.patchMap(secret, secretsRequest);

        attachImages(secret, secretsRequest.assetIds(), userId);

        return secret;
    }

    /**
     * 요청에 실린 목록을 이 비밀에 붙는 이미지의 전부로 삼는다.
     *
     * <p>앞서는 빈 목록을 「안 보냈다」와 같이 다뤘다. 그래서 이미지 없이 텍스트만 남기는 저장이 이미지를 그대로 둔 채 끝났고, 붙어 있던 이미지를 모두 뗀
     * 수정도 반영되지 않았다. 필드를 보내지 않는 것이 부분 수정이고, 빈 배열은 「이 목록을 비운다」는 지시다. {@code null} 인지만 본다.
     */
    private void attachImages(final Secrets secret, final Set<String> assetIds, final UUID userId) {
        if (Objects.isNull(assetIds)) {
            return;
        }
        secret.assignImages(loadOwnedImages(assetIds, userId));
    }

    /**
     * 비밀에 붙일 자산을 읽는다. 본인이 올린 이미지가 아니면 거절한다.
     *
     * <p>앞서는 id 목록을 그대로 조회해 붙였다. 자산 id 만 알면 남이 올린 파일을 자기 비밀에 매달 수 있었다는 뜻이다. 프로필 이미지 교체가 이미 같은
     * 검사를 하고 있어({@code EditMyProfileUseCase}) 같은 규칙을 여기에도 맞춘다.
     *
     * <p>조회되지 않은 id 는 따로 세지 않는다. 존재하지 않는 id 와 남의 id 를 응답으로 구분해 주면 그 자체가 자산 존재 여부를 알려 주는 통로가 된다.
     *
     * <p>빈 목록이면 조회하지 않는다. 아이디가 하나도 없는 {@code in ()} 질의는 DB 에 따라 문법 오류가 되고, 결과가 빈 목록인 것은 어느 쪽이든 같다.
     */
    private List<Asset> loadOwnedImages(final Set<String> assetIds, final UUID userId) {
        if (assetIds.isEmpty()) {
            return List.of();
        }

        final List<Asset> assets = assetRepository.findByIdIn(
                assetIds.stream().map(UUID::fromString).toList());

        for (Asset asset : assets) {
            if (!asset.isUploadedBy(userId)) {
                throw new AssetNotOwnedException();
            }
            if (!asset.isImage()) {
                throw new AssetNotImageException();
            }
        }

        return assets;
    }

    @Transactional
    public void deleteSecrets(final String id, final UUID userId) {
        try {
            secretsRepository.deleteByIdAndUserId(UUID.fromString(id), userId);
        } catch (Exception e) {
            throw new SecretNotFoundException();
        }
    }
}
