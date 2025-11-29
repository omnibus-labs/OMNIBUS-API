package umonaz.omnibus.assets.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.assets.rdb.entity.Assets;

public interface AssetsRepository extends JpaRepository<Assets, UUID>{
    
    Optional<Assets> findByEncryptFileName(final String encryptFileName);
    
    Optional<Assets> findByFileName(final String fileName);

    List<Assets> findByIdIn(Collection<UUID> ids);
}
