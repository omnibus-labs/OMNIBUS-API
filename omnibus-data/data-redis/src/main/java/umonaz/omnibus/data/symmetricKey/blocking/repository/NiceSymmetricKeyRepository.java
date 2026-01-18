package umonaz.omnibus.data.symmetricKey.blocking.repository;

import org.springframework.data.repository.CrudRepository;

import umonaz.omnibus.account.domain.model.NiceSymmetricKey;

public interface NiceSymmetricKeyRepository extends CrudRepository<NiceSymmetricKey, String>{

}