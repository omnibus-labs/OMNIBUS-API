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

    /**
     * 회수되지 않은 자산 단건.
     *
     * <p>회수된 자산은 없는 것으로 본다. 파일은 이미 스토리지에서 지워졌고 사용 용량 합계에도 잡히지 않으므로, 프로필에 다시 연결되거나 이미지로 내려가면
     * 깨진 URL 이 된다.
     */
    Optional<Asset> findByIdAndDeletedAtIsNull(final UUID id);

    /** 회수되지 않은 자산 단건. {@link #findByIdAndDeletedAtIsNull} 과 같은 이유로 회수분을 제외한다. */
    Optional<Asset> findByEncryptFileNameAndDeletedAtIsNull(final String encryptFileName);

    List<Asset> findByIdIn(Collection<UUID> ids);

    /**
     * 업로더가 올린 자산의 바이트 합계.
     *
     * <p>file_size 컬럼 추가 이전 자산은 NULL 이라 합계에서 빠진다. 삭제된 자산도 제외하므로, 자산이 지워지는 순간 사용량은 별도 회수 로직 없이 줄어든다.
     */
    @Query("select coalesce(sum(a.fileSize), 0) from Asset a where a.uploaderId = :uploaderId and a.deletedAt is null")
    long sumFileSizeByUploaderId(@Param("uploaderId") final UUID uploaderId);
}
