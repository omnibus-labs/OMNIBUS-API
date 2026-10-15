package umonaz.omnibus.asset.adapter;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotFoundException;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.door.repository.DoorRepository;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.repository.UserRepository;

@Loader
@RequiredArgsConstructor
public class AssetJpaLoader implements AssetLoader {

    // repository
    private final AssetRepository assetRepository;

    private final UserRepository userRepository;

    private final TimeLineRepository timeLineRepository;

    private final SecretsRepository secretsRepository;

    private final DoorRepository doorRepository;

    @Override
    public List<Asset> loadByUploaderId(final UUID uploaderId) {
        return assetRepository.findAllByUploaderIdAndDeletedAtIsNull(uploaderId);
    }

    @Override
    public Asset loadByEncryptFileName(String encryptFileName) {
        return assetRepository
                .findByEncryptFileNameAndDeletedAtIsNull(encryptFileName)
                .orElseThrow(AssetNotFoundException::new);
    }

    @Override
    public Asset loadById(UUID id) {
        return assetRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(AssetNotFoundException::new);
    }

    @Override
    public List<Asset> loadByIds(Collection<UUID> ids) {
        return assetRepository.findByIdIn(ids);
    }

    @Override
    public long sumFileSizeByUploaderId(UUID uploaderId) {
        return assetRepository.sumFileSizeByUploaderId(uploaderId);
    }

    /**
     * 네 참조처를 차례로 확인한다.
     *
     * <p>회수 경로에서만 부르는 데다 첫 참조를 만나면 멈추므로, 한 번에 묶는 네이티브 쿼리를 두지 않았다. 각 조회는 FK 인덱스를 그대로 탄다.
     *
     * <p>같은 트랜잭션에서 연결을 끊은 직후에 부르는 것을 전제로 한다. 파생 쿼리라 Hibernate 가 실행 전에 변경분을 flush 하므로, 방금 끊은
     * {@code users.image_id} 는 참조로 잡히지 않는다.
     *
     * <p>문의 낙서 PNG({@code door.doodle_image_asset_id})도 참조처다. 낙서는 사용자가 올린 자산이라 회수 대상이고, 여기서 빠지면
     * 같은 이미지를 프로필에서 떼어 낸 순간 문에 붙어 있는 낙서 파일까지 함께 지워진다.
     */
    @Override
    public boolean isReferenced(final UUID assetId) {
        return userRepository.existsByImage_Id(assetId)
                || timeLineRepository.existsByImages_Id(assetId)
                || secretsRepository.existsByImages_Id(assetId)
                || doorRepository.existsByDoodleImage_Id(assetId);
    }
}
