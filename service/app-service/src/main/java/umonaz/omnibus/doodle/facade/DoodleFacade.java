package umonaz.omnibus.doodle.facade;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;
import umonaz.omnibus.doodle.port.in.DeleteDoodleImageService;
import umonaz.omnibus.doodle.port.in.SaveDoodleImageService;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.file.UploadFile;

@Service
@RequiredArgsConstructor
public class DoodleFacade implements DoodleService {

    // usecase
    private final SaveDoodleImageService saveDoodleImageService;

    private final DeleteDoodleImageService deleteDoodleImageService;

    // service
    private final DoorFacade doorFacade;

    @Override
    public Asset saveDoodleImage(final UUID doorId, final UUID uploaderId, final UploadFile image) {
        return saveDoodleImageService.execute(DoodleImageCommand.builder()
                .doorId(doorId)
                .uploaderId(uploaderId)
                .image(image)
                .build());
    }

    @Override
    public Asset saveMyDoodleImage(final String userId, final UploadFile image) {
        return saveDoodleImage(doorFacade.findMyDoorOrDefault(userId).getId(), UUID.fromString(userId), image);
    }

    @Override
    public void deleteMyDoodleImage(final String userId) {
        deleteDoodleImageService.execute(doorFacade.findMyDoorOrDefault(userId).getId());
    }
}
