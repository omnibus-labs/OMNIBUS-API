package umonaz.omnibus.secrets.facade;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.secrets.SecretService;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.users.domain.model.entity.Users;

@Component
@RequiredArgsConstructor
public class SecretsFacade {
    private final SecretService secretsService;
    private final GetAssetUseCase assetService;

    public Secrets createSecrets(final SecretsCommand secretsRequest, final Users user) {
        return secretsService.createSecrets(secretsRequest, user);
    }

    public List<Secrets> findSecrets(final UUID userId) {
        return secretsService.findSecrets(userId);
    }

    public Secrets patchSecrets(final String id, final SecretsCommand secretsRequest, final UUID userId) {
        return secretsService.patchSecrets(id, secretsRequest, userId);
    }

    public void deleteSecrets(final String id, final UUID userId) {
        secretsService.deleteSecrets(id, userId);
    }
}
