package umonaz.omnibus.secrets;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.policy.AssetAttachPolicy;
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

    private void attachImages(final Secrets secret, final Set<String> assetIds, final UUID userId) {
        if (Objects.isNull(assetIds)) {
            return;
        }
        secret.assignImages(loadOwnedImages(assetIds, userId));
    }

    private List<Asset> loadOwnedImages(final Set<String> assetIds, final UUID userId) {
        if (assetIds.isEmpty()) {
            return List.of();
        }

        return AssetAttachPolicy.validateOwnedImages(
                assetRepository.findByIdIn(
                        assetIds.stream().map(UUID::fromString).toList()),
                userId);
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
