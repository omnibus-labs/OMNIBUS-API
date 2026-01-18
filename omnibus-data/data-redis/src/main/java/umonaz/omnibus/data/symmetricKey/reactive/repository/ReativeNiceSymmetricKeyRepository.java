package umonaz.omnibus.data.symmetricKey.reactive.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;

public interface ReativeNiceSymmetricKeyRepository extends ReactiveCrudRepository<NiceSymmetricKey, String>{

} 
