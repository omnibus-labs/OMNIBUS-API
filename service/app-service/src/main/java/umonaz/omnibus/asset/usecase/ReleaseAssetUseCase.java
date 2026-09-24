package umonaz.omnibus.asset.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.event.DeleteImageEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class ReleaseAssetUseCase implements ReleaseAssetService {

    private final AssetLoader assetLoader;

    private final EventPublisher eventPublisher;

    /**
     * 연결이 끊긴 자산을 회수한다.
     *
     * <p>세 가지를 차례로 확인하고 하나라도 걸리면 손대지 않는다.
     *
     * <ul>
     *   <li>업로더가 본인이 아닌 자산 — 시드가 넣은 공용 리소스(업로더 없음)와 남의 자산이 여기 걸린다. 프로필 하나 바꿨다고 서비스 공용 이미지를 지울
     *       수는 없다.
     *   <li>이미 회수된 자산 — 같은 요청이 두 번 들어와도 삭제 이벤트가 두 번 나가지 않는다.
     *   <li>아직 참조가 남은 자산 — 타임라인·비밀에도 붙여 둔 이미지는 프로필에서만 뗀 것이라 살려 둔다. 교체 요청이 지금 것과 같은 자산을 가리킬
     *       때도 {@code users.image_id} 가 그대로라 여기서 걸러진다.
     * </ul>
     *
     * <p>저장은 더티체킹에 맡긴다. 스토리지 객체는 커밋된 뒤 워커가 지운다. 파일을 먼저 지우면 트랜잭션이 롤백됐을 때 자산 행만 남고 파일이 사라진다.
     */
    @Override
    @Transactional
    public void execute(final Asset asset, final UUID ownerId) {
        if (Objects.isNull(asset) || !asset.isUploadedBy(ownerId) || asset.isDeleted()) {
            return;
        }
        if (assetLoader.isReferenced(asset.getId())) {
            return;
        }

        asset.delete();
        eventPublisher.publish(
                DeleteImageEvent.builder().fileName(asset.getFileName()).build());
    }
}
