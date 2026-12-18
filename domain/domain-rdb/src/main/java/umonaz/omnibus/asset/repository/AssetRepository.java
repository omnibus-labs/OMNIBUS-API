package umonaz.omnibus.asset.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetRepository extends JpaRepository<Asset, UUID> {

    Optional<Asset> findByEncryptFileName(final String encryptFileName);

    Optional<Asset> findByFileName(final String fileName);

    Optional<Asset> findByIdAndDeletedAtIsNull(final UUID id);

    Optional<Asset> findByEncryptFileNameAndDeletedAtIsNull(final String encryptFileName);

    List<Asset> findByIdIn(Collection<UUID> ids);

    List<Asset> findAllByUploaderIdAndDeletedAtIsNull(final UUID uploaderId);

    @Query("select coalesce(sum(a.fileSize), 0) from Asset a where a.uploaderId = :uploaderId and a.deletedAt is null")
    long sumFileSizeByUploaderId(@Param("uploaderId") final UUID uploaderId);
}
