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

    /**
     * 카탈로그 이름으로 꾸미기를 찾는다. 함께 읽는 범위는 {@link #findById} 와 같다.
     *
     * <p>문 생성이 붙이는 기본 손잡이·페인트를 id 리터럴 대신 이 조회로 찾는다. id 는 시드가 이름에서 유도한 값이라
     * ({@code UUID.nameUUIDFromBytes("door_decoration:<key>")}) 코드에 박아 두면 시드 key 를 한 글자만 바꿔도 조용히
     * 어긋나고, 시드를 거치지 않고 채운 환경에는 그런 행이 아예 없다.
     *
     * <p>단건이 아니라 목록으로 받는다. {@code name} 에 유니크 제약이 없어 같은 이름이 둘 있으면 단건 조회는 예외로 터지는데,
     * 기본 꾸미기를 고르다 문 생성을 막을 이유가 없다. 고르는 쪽에서 타입까지 보고 하나를 집는다.
     */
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
