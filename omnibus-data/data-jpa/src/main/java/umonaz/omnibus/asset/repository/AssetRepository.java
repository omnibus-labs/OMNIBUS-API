package umonaz.omnibus.asset.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetRepository extends JpaRepository<Asset, UUID>{
    
    Optional<Asset> findByEncryptFileName(final String encryptFileName);
    
    Optional<Asset> findByFileName(final String fileName);

    List<Asset> findByIdIn(Collection<UUID> ids);
}
