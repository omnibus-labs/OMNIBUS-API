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

    List<Asset> findByIdIn(Collection<UUID> ids);

    /**
     * 업로더가 올린 자산의 바이트 합계.
     *
     * <p>file_size 컬럼 추가 이전 자산은 NULL 이라 합계에서 빠진다. 삭제된 자산도 제외하므로, 자산이 지워지는 순간 사용량은 별도 회수 로직 없이 줄어든다.
     */
    @Query("select coalesce(sum(a.fileSize), 0) from Asset a where a.uploaderId = :uploaderId and a.deletedAt is null")
    long sumFileSizeByUploaderId(@Param("uploaderId") final UUID uploaderId);
}
