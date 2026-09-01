package umonaz.omnibus.doodle.facade;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.port.in.DeleteDoodleImageService;
import umonaz.omnibus.doodle.port.in.SaveDoodleImageService;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.doodle.usecase.RegisterDoodleUseCase;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.file.UploadFile;

@Service
@RequiredArgsConstructor
public class DoodleFacade implements DoodleService {

    // usecase
    private final RegisterDoodleUseCase registerDoodleUseCase;

    private final SaveDoodleImageService saveDoodleImageService;

    private final DeleteDoodleImageService deleteDoodleImageService;

    // service
    private final DoorFacade doorFacade;

    @Override
    public Doodles createDoodle(String authorUserId, String ownerUserId, DoodleContentCommand doodlesCommand) {
        return registerDoodleUseCase.register(DoodleCommand.builder()
                .senderUserId(authorUserId)
                .ownerUserId(ownerUserId)
                .doodleContentCommand(doodlesCommand)
                .build());
    }

    @Override
    public Asset saveDoodleImage(final UUID doorId, final UUID uploaderId, final UploadFile image) {
        return saveDoodleImageService.execute(DoodleImageCommand.builder()
                .doorId(doorId)
                .uploaderId(uploaderId)
                .image(image)
                .build());
    }

    /**
     * 내 문의 낙서를 저장한다. 문을 고르는 규칙만 피드와 다르고, 저장 자체는 같은 흐름을 지난다.
     *
     * <p>{@code findMyDoorOrDefault} 로 문을 찾는다. 조회(GET /api/mydoor)·지우개 차감과 같은 규칙이라,
     * 문을 아직 만들지 않은 사용자가 낙서만 저장하지 못하는 일이 없다.
     */
    @Override
    public Asset saveMyDoodleImage(final String userId, final UploadFile image) {
        return saveDoodleImage(doorFacade.findMyDoorOrDefault(userId).getId(), UUID.fromString(userId), image);
    }

    @Override
    public void deleteMyDoodleImage(final String userId) {
        deleteDoodleImageService.execute(doorFacade.findMyDoorOrDefault(userId).getId());
    }
}
