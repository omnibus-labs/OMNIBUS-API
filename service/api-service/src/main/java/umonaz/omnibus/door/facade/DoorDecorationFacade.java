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

    /**
     * 모든 DoorDecoration 조회
     * @return List
     */
    @Override
    public List<DoorDecoration> findDoorDecorations() {
        return getDoorDecorationService.execute();
    }

    /**
     * 여러 pk로 DoorDecoration 조회
     * @param ids
     * @return List
     */
    @Override
    public List<DoorDecoration> findDoorDecorations(final Collection<String> doorDecorationIds) {
        return getDoorDecorationService.execute(
                doorDecorationIds.stream().map(UUID::fromString).toList());
    }

    /**
     * 여러 pk로 특정 타입의 DoorDecoration 포함 자식 조회
     * @param <T>
     * @param ids
     * @param classInstance
     * @return List
     */
    @Override
    public <T extends DoorDecoration> List<T> findDoorDecorations(
            final Collection<String> doorDecorationIds, Class<T> classInstance) {
        return getDoorDecorationService.execute(
                doorDecorationIds.stream().map(UUID::fromString).toList(), classInstance);
    }

    /**
     * 단일 pk로 특정 DoorDecoration 조회
     * @param doorDecorationId
     * @return DoorDecoration
     */
    @Override
    public DoorDecoration findDoorDecoration(final String doorDecorationId) {
        return getDoorDecorationService.execute(UUID.fromString(doorDecorationId));
    }

    /**
     * 단일 pk로 특정 타입의 DoorDecoration 포함 자식 조회
     * @param <T>
     * @param doorDecorationId
     * @param classInstance
     * @return T
     */
    @Override
    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance) {
        return getDoorDecorationService.execute(UUID.fromString(doorDecorationId), classInstance);
    }

    /**
     * 카탈로그 이름으로 특정 타입의 DoorDecoration 조회
     * @param <T>
     * @param name
     * @param classInstance
     * @return Optional
     */
    @Override
    public <T extends DoorDecoration> Optional<T> findDoorDecorationByName(final String name, Class<T> classInstance) {
        return getDoorDecorationService.executeByName(name, classInstance);
    }

    /**
     *  DoorDecoration 생성 관련 로직 처리
     */

    /**
     * DoorDecoration 생성
     * @param doorDecorationCommand
     * @return DoorDecoration
     */
    @Override
    public DoorDecoration createDoorDecoration(DoorDecorationCommand doorDecorationCommand) {
        return registerDoorDecorationService.execute(doorDecorationCommand);
    }

    /**
     *  DoorDecoration 수정 관련 로직 처리
     */

    /**
     * DoorDecoration 수정
     * @param findDoorDecoration
     * @param doorDecorationCommand
     * @return DoorDecoration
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
