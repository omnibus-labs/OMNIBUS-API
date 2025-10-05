package com.omnibus.application.secrets.facade;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.application.secrets.SecretService;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.secrets.Secrets;
import com.omnibus.web.rest.secrets.dto.SecretsRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
public class SecretsFacade {
    private final SecretService secretsService;
    private final AssetsService assetService;
    
    public Secrets createSecrets(final SecretsRequest secretsRequest){
        Secrets secrets = secretsService.createSecrets(secretsRequest);
        System.out.println(secretsRequest.assetIds());
        return setRelationShip(secrets, secretsRequest.assetIds());
    }

    private Secrets setRelationShip(final Secrets secrets,final Set<String> assets){
        if(Objects.nonNull(assets) && !assets.isEmpty()){
            List<Assets> result = assetService.findAssets(assets);
            System.out.println(result.toString());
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

    public Secrets createDummySecrets(){
        return secretsService.createDummySecrets();
    }

    public Secrets patchSecrets(final String id, final SecretsRequest secretsRequest){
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
