package umonaz.omnibus.secrets;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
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

        Set<String> assetIds = secretsRequest.assetIds();
        if (Objects.nonNull(assetIds) && !assetIds.isEmpty()) {
            List<Asset> result = assetRepository.findByIdIn(
                    assetIds.stream().map(UUID::fromString).toList());
            secret.assignImages(result);
        }

        return secret;
    }

    @Transactional
    public Secrets patchSecrets(final String id, final SecretsCommand secretsRequest, final UUID userId) {
        Secrets secret = findSecrets(id, userId);
        secretsMapper.patchMap(secret, secretsRequest);

        if (Objects.nonNull(secretsRequest.assetIds())
                && !secretsRequest.assetIds().isEmpty()) {
            Set<String> assetIds = secretsRequest.assetIds();

            List<Asset> result = assetRepository.findByIdIn(
                    assetIds.stream().map(UUID::fromString).toList());
            secret.assignImages(result);
        }

        return secret;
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
