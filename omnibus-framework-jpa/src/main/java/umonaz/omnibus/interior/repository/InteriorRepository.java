package umonaz.omnibus.interior.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.interior.rdb.entity.Interior;

public interface InteriorRepository extends JpaRepository<Interior, UUID>{

    @EntityGraph(attributePaths = {"image"})
    List<Interior> findByIdIn(Collection<UUID> ids);
    
    @Override
    @EntityGraph(attributePaths = {"image"})
    List<Interior> findAll();

    boolean existsByIdIn(Collection<UUID> ids);
} 
