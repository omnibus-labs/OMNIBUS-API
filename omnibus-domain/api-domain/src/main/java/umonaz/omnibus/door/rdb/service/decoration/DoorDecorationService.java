package umonaz.omnibus.door.rdb.service.decoration;

import java.util.Collection;
import java.util.List;

import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationCommand;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationPatchCommand;


public interface DoorDecorationService {

    public DoorDecoration findDoorDecoration(final String doorDecorationId);

    public List<DoorDecoration> findDoorDecorations(final Collection<String> doorDecorationIds);

    public <T extends DoorDecoration> List<T> findDoorDecorations(final Collection<String> doorDecorationIds, Class<T> classInstance);

    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance);

    public List<DoorDecoration> findDoorDecorations();
    
    public DoorDecoration patchDoorDecoration(final String doorDecorationId, DoorDecorationPatchCommand doorDecorationCommand);

    public DoorDecoration createDoorDecoration(DoorDecorationCommand doorDecorationCommand);

    public void deleteDoorDecoration(final String doorDecorationId);
}
