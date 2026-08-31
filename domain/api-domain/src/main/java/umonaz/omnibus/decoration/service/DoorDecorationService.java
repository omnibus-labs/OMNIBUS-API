package umonaz.omnibus.decoration.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import umonaz.omnibus.decoration.domain.command.DoorDecorationCommand;
import umonaz.omnibus.decoration.domain.command.DoorDecorationPatchCommand;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;

public interface DoorDecorationService {

    public DoorDecoration findDoorDecoration(final String doorDecorationId);

    public List<DoorDecoration> findDoorDecorations(final Collection<String> doorDecorationIds);

    public <T extends DoorDecoration> List<T> findDoorDecorations(
            final Collection<String> doorDecorationIds, Class<T> classInstance);

    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance);

    public <T extends DoorDecoration> Optional<T> findDoorDecorationByName(final String name, Class<T> classInstance);

    public List<DoorDecoration> findDoorDecorations();

    public DoorDecoration patchDoorDecoration(
            final String doorDecorationId, DoorDecorationPatchCommand doorDecorationCommand);

    public DoorDecoration createDoorDecoration(DoorDecorationCommand doorDecorationCommand);

    public void deleteDoorDecoration(final String doorDecorationId);
}
