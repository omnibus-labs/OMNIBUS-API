package umonaz.omnibus.data.symmetricKey.blocking.repository;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.repository.CrudRepository;

import umonaz.omnibus.account.domain.model.NiceSymmetricKey;
import umonaz.omnibus.data.config.blocking.RedisConfig;

@ConditionalOnBean( RedisConfig.class )
public interface NiceSymmetricKeyRepository extends CrudRepository<NiceSymmetricKey, String>{

}