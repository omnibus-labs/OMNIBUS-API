package umonaz.omnibus.doodle.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;
import umonaz.omnibus.doodle.domain.policy.DoodleImagePolicy;
import umonaz.omnibus.doodle.port.in.DeleteDoodleImageService;
import umonaz.omnibus.doodle.port.in.SaveDoodleImageService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.service.annotation.UseCase;

/**
 * 문에 붙은 낙서 PNG 를 갈아 끼운다. 저장과 삭제가 한 클래스에 있다.
 *
 * <p>둘이 하는 일이 「문의 낙서 자산을 다른 것으로 바꾸고, 떼어 낸 자산을 회수에 넘긴다」로 같고
 * 삭제는 그 자리에 아무것도 넣지 않는 경우일 뿐이다. 나누어 두면 회수 처리가 두 곳에 생기는데, 한쪽만
 * 고치면 지운 낙서 파일이 스토리지에 그대로 남는 식으로 조용히 어긋난다.
 */
@UseCase
@RequiredArgsConstructor
public class ChangeDoodleImageUseCase implements SaveDoodleImageService, DeleteDoodleImageService {

    private final DoorLoader doorLoader;

    private final AssetService assetService;

    private final ReleaseAssetService releaseAssetService;

    /** 자산 URL 앞에 붙는 경로. 프로필 이미지와 같은 값을 써야 앱이 낙서만 다른 규칙으로 조립하지 않는다. */
    @Value("${asset.full-url}")
    private String assetFullUrl;

    /**
     * 문의 낙서를 올라온 PNG 한 장으로 갈아 끼운다.
     *
     * <p>순서가 중요하다. 파일을 먼저 검사하고, 문을 읽고, 새 자산을 만든 뒤에 이전 자산을 떼어 낸다.
     * 검사를 뒤로 미루면 거절할 요청이 이미 스토리지에 파일을 하나 남긴 뒤가 되고, 이전 자산을 먼저
     * 지우면 새 저장이 실패했을 때 낙서가 통째로 사라진다.
     */
    @Override
    @Transactional
    public Asset execute(final DoodleImageCommand doodleImageCommand) {
        DoodleImagePolicy.validate(doodleImageCommand.image());

        final Door door = doorLoader.loadById(doodleImageCommand.doorId());

        final Asset uploaded = assetService.createAsset(AssetCommand.builder()
                .file(doodleImageCommand.image())
                .prefixPath(assetFullUrl)
                .uploaderId(doodleImageCommand.uploaderId())
                .build());

        release(door.changeDoodleImage(uploaded));

        return uploaded;
    }

    /** 낙서를 통째로 지운다. 낙서가 없는 문에 불러도 아무 일도 하지 않는다. */
    @Override
    @Transactional
    public void execute(final UUID doorId) {
        release(doorLoader.loadById(doorId).changeDoodleImage(null));
    }

    /**
     * 떼어 낸 자산을 회수에 넘긴다.
     *
     * <p>여기서 직접 지우지 않는 것은 판단 기준이 이 흐름 밖에 있기 때문이다 — 같은 이미지가 타임라인에도
     * 붙어 있으면 살려 둬야 하고, 실제 파일 삭제는 커밋된 뒤 워커가 한다.
     *
     * <p>주인 인자로 이전 자산의 업로더를 그대로 넘긴다. 피드 낙서는 올린 사람과 문 주인이 다르고 교체할
     * 때마다 바뀌어, 「지금 요청한 사람」을 넘기면 남이 올린 이전 낙서가 영영 회수되지 않는다. 시드가 넣은
     * 공용 자산은 업로더가 없어 {@code isUploadedBy(null)} 이 false 라 그대로 걸러진다.
     */
    private void release(final Asset previous) {
        if (Objects.isNull(previous)) {
            return;
        }
        releaseAssetService.execute(previous, previous.getUploaderId());
    }
}
