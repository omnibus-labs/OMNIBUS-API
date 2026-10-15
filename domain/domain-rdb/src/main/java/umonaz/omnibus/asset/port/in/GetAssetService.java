package umonaz.omnibus.asset.port.in;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;

public interface GetAssetService {

    /** 업로더 본인이 올린, 회수되지 않은 자산 목록. */
    public List<Asset> findUploadedBy(final UUID uploaderId);

    public Asset execute(final UUID id);

    public Asset execute(final String encryptFileName);

    public List<Asset> execute(final Collection<UUID> ids);

    /** 업로더가 사용 중인 저장 용량(byte). */
    public long sumUsedStorage(final UUID uploaderId);
}
