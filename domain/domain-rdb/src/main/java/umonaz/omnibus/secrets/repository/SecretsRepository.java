package umonaz.omnibus.secrets.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.secrets.rdb.entity.Secrets;

public interface SecretsRepository extends JpaRepository<Secrets, UUID> {

    @EntityGraph(attributePaths = {"images"})
    List<Secrets> findAllByUserId(final UUID userId);

    @EntityGraph(attributePaths = {"images"})
    Optional<Secrets> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);

    /** 이 자산을 담고 있는 비밀이 있는지. 자산 회수 전 참조 확인용이다. */
    boolean existsByImages_Id(final UUID assetId);
}
