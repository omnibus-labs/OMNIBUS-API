package umonaz.omnibus.decoration.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;

public interface DoorDecorationRepository extends JpaRepository<DoorDecoration, UUID> {

    Boolean existsByIdIn(Collection<UUID> ids);

    @Query(
            value =
                    """
            select decoration
            from DoorDecoration decoration
            left join fetch decoration.image decorationImage
            left join fetch treat( decoration as Sign ).asset signImage
            left join fetch treat( decoration as Handle ).variants handleVariants
            left join fetch handleVariants.image handleVariantImage
            where decoration.id in (:ids)
            """)
    List<DoorDecoration> findByIdIn(Collection<UUID> ids);

    @Override
    @Query(
            value =
                    """
            select decoration
            from DoorDecoration decoration
            left join fetch decoration.image decorationImage
            left join fetch treat( decoration as Sign ).asset signImage
            left join fetch treat( decoration as Handle ).variants handleVariants
            left join fetch handleVariants.image handleVariantImage
            where decoration.id = :id
            """)
    Optional<DoorDecoration> findById(UUID id);

    @Query(
            value =
                    """
            select decoration
            from DoorDecoration decoration
            left join fetch decoration.image decorationImage
            left join fetch treat( decoration as Sign ).asset signImage
            left join fetch treat( decoration as Handle ).variants handleVariants
            left join fetch handleVariants.image handleVariantImage
            where decoration.name = :name
            """)
    List<DoorDecoration> findAllByName(final String name);

    @Override
    @Query(
            value =
                    """
            select decoration
            from DoorDecoration decoration
            left join fetch decoration.image decorationImage
            left join fetch treat( decoration as Sign ).asset signImage
            left join fetch treat( decoration as Handle ).variants handleVariants
            left join fetch handleVariants.image handleVariantImage
            """)
    List<DoorDecoration> findAll();
}
