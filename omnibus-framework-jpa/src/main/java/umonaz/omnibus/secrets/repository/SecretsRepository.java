package umonaz.omnibus.secrets.repository;

import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.secrets.rdb.entity.Secrets;


public interface SecretsRepository extends JpaRepository<Secrets, UUID>{

    Integer countByIdIn(Collection<UUID> id);
}
