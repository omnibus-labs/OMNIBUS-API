package umonaz.omnibus.door.facade;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import umonaz.omnibus.decoration.domain.command.DoorDecorationCommand;
import umonaz.omnibus.decoration.domain.command.DoorDecorationPatchCommand;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.port.in.EditDoorDecorationService;
import umonaz.omnibus.decoration.port.in.GetDoorDecorationService;
import umonaz.omnibus.decoration.port.in.RegisterDoorDecorationService;
import umonaz.omnibus.decoration.service.DoorDecorationService;

@Service
@RequiredArgsConstructor
public class DoorDecorationFacade implements DoorDecorationService {

    // service - useCase
    private final GetDoorDecorationService getDoorDecorationService;

    private final EditDoorDecorationService editDoorDecorationService;

    private final RegisterDoorDecorationService registerDoorDecorationService;

    /**
     *  DoorDecoration 조회 관련 로직 처리
     */
    @Override
    public List<DoorDecoration> findDoorDecorations() {
        return getDoorDecorationService.execute();
    }

    @Override
    public List<DoorDecoration> findDoorDecorations(final Collection<String> doorDecorationIds) {
        return getDoorDecorationService.execute(
                doorDecorationIds.stream().map(UUID::fromString).toList());
    }

    @Override
    public <T extends DoorDecoration> List<T> findDoorDecorations(
            final Collection<String> doorDecorationIds, Class<T> classInstance) {
        return getDoorDecorationService.execute(
                doorDecorationIds.stream().map(UUID::fromString).toList(), classInstance);
    }

    @Override
    public DoorDecoration findDoorDecoration(final String doorDecorationId) {
        return getDoorDecorationService.execute(UUID.fromString(doorDecorationId));
    }

    @Override
    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance) {
        return getDoorDecorationService.execute(UUID.fromString(doorDecorationId), classInstance);
    }

    @Override
    public <T extends DoorDecoration> Optional<T> findDoorDecorationByName(final String name, Class<T> classInstance) {
        return getDoorDecorationService.executeByName(name, classInstance);
    }

    /**
     *  DoorDecoration 생성 관련 로직 처리
     */
    @Override
    public DoorDecoration createDoorDecoration(DoorDecorationCommand doorDecorationCommand) {
        return registerDoorDecorationService.execute(doorDecorationCommand);
    }

    /**
     *  DoorDecoration 수정 관련 로직 처리
     */
    @Override
    public DoorDecoration patchDoorDecoration(
            final String doorDecorationId, DoorDecorationPatchCommand doorDecorationCommand) {
        return editDoorDecorationService.patch(UUID.fromString(doorDecorationId), doorDecorationCommand);
    }

    @Override
    public void deleteDoorDecoration(final String doorDecorationId) {
        editDoorDecorationService.delete(UUID.fromString(doorDecorationId));
    }
}
