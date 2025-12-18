package umonaz.omnibus.secrets.facade;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.assets.AssetsService;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.assets.usecase.GetAssetsUseCase;
import umonaz.omnibus.secrets.SecretService;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.entity.Secrets;

@Component
@RequiredArgsConstructor
@Transactional
public class SecretsFacade {
    private final SecretService secretsService;
    private final GetAssetsUseCase assetService;
    
    public Secrets createSecrets(final SecretsCommand secretsRequest){
        Secrets secrets = secretsService.createSecrets(secretsRequest);
        return setRelationShip(secrets, secretsRequest.assetIds());
    }

    private Secrets setRelationShip(final Secrets secrets,final Set<String> assets){
        if(Objects.nonNull(assets) && !assets.isEmpty()){
            List<Assets> result = assetService.execute(
                assets.stream()
                      .map(UUID::fromString)
                      .toList()
            );
            result.stream().forEach(asset -> asset.setRelationShip(secrets));
        }

        return secretsService.updateSecrets(secrets);
    }

    public List<Secrets> findSecrets(){
        return secretsService.findSecrets();
    }

    public Secrets findSecrets(final String id){
        return secretsService.findSecrets(id);
    }

    public boolean existSecrets(final Collection<UUID> secretsIds){
        return secretsService.existSecrets(secretsIds);
    }

    public Secrets createSecrets(final Secrets secrets){
        return secretsService.createSecrets(secrets);
    }

    public Secrets patchSecrets(final String id, final SecretsCommand secretsRequest){
        Secrets Secrets = secretsService.findSecrets(id);

        if(Objects.nonNull(secretsRequest.assetIds()) && !secretsRequest.assetIds().isEmpty()){
            secretsService.patchSecrets(id, secretsRequest);
            return setRelationShip(Secrets, secretsRequest.assetIds());
        }
        else{
            return secretsService.patchSecrets(id, secretsRequest);
        }
    }

    public void deleteSecrets(){
        secretsService.deleteSecretss();
    }

    public void deleteSecrets(final String id){  
        secretsService.deleteSecrets(id);
    }
}
