package umonaz.omnibus.interior.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.interior.rdb.entity.Interior;

public interface InteriorRepository extends JpaRepository<Interior, UUID>{

    @Query( value =
            """
            select i
            from Interior i
            join fetch i.image
            left join fetch treat( i as Prop ).variant variant
            left join fetch variant.options option
            left join fetch option.image optionImage
            where i.id in (:ids)            
            """
    )
    List<Interior> findByIdIn(Collection<UUID> ids);
    
    @Override
    @Query( value =
            """
            select i
            from Interior i
            join fetch i.image
            left join fetch treat( i as Prop ).variant variant
            left join fetch variant.options option
            left join fetch option.image optionImage            
            """
    )
    List<Interior> findAll();

    boolean existsByIdIn(Collection<UUID> ids);
} 
