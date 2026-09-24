package umonaz.omnibus.asset.port.out;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetLoader {

    /** 업로더 본인이 올린, 회수되지 않은 자산 목록. */
    public List<Asset> loadByUploaderId(final UUID uploaderId);

    public Asset loadById(final UUID id);

    public Asset loadByEncryptFileName(final String encryptFileName);

    public List<Asset> loadByIds(final Collection<UUID> ids);

    /** 업로더가 올린 자산의 바이트 합계. 자산이 없으면 0 이다. */
    public long sumFileSizeByUploaderId(final UUID uploaderId);

    /**
     * 다른 곳에서 아직 쓰고 있는 자산인지.
     *
     * <p>사용자가 올린 자산이 붙을 수 있는 자리는 프로필 이미지·타임라인·비밀 세 곳뿐이다. 문 장식·인테리어·광고가 참조하는 자산은 시드가 넣은 공용
     * 리소스라 업로더가 없고, 애초에 회수 대상이 아니다.
     */
    public boolean isReferenced(final UUID assetId);
}
