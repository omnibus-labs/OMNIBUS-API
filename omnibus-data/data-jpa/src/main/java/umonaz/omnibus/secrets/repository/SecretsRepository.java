package umonaz.omnibus.secrets.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.secrets.rdb.entity.Secrets;


public interface SecretsRepository extends JpaRepository<Secrets, UUID>{

    @Override
    @EntityGraph( attributePaths = {"assets"} )
    List<Secrets> findAll();

    @Override
    @EntityGraph( attributePaths = {"assets"} )
    Optional<Secrets> findById( final UUID secretsId );

    Integer countByIdIn(Collection<UUID> id);
}
