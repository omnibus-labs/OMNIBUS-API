package umonaz.omnibus.secrets;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.secrets.exception.SecretNotFoundException;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.secrets.mapper.SecretsMapper;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.entity.Secrets;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SecretService {

    private final SecretsRepository secretsRepository;
    private final SecretsMapper SecretsMapper;

    public List<Secrets> findSecrets(){
        return secretsRepository.findAll();      
    }

    public Secrets findSecrets(final String id){
        return secretsRepository.findById(UUID.fromString(id))
                                 .orElseThrow(SecretNotFoundException::new);
    }

    public boolean existSecrets(final Collection<UUID> secretsIds){
        return secretsRepository.countByIdIn(secretsIds).equals(secretsIds.size());
    }

    @Transactional
    public Secrets createSecrets(final SecretsCommand secretsRequest){
        return secretsRepository.save(secretsRequest.toEntity());
    }

    @Transactional
    public Secrets createSecrets(final Secrets secrets){
        return secretsRepository.save(secrets);
    }

    @Transactional
    public Secrets updateSecrets(final Secrets secrets){
        return secretsRepository.save(secrets);
    }


    @Transactional
    public Secrets patchSecrets(final String id, final SecretsCommand secretsRequest){
        Secrets Secrets = findSecrets(id);
        SecretsMapper.patchMap(Secrets, secretsRequest);
        return Secrets;
    }
    
    @Transactional
    public void deleteSecrets(final String id){
        secretsRepository.deleteById(UUID.fromString(id));
    }

    @Transactional
    public void deleteSecretss(){
        secretsRepository.deleteAll();
    }
}
