package umonaz.omnibus.door.rdb.service.decoration;

import java.util.UUID;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationPatchCommand;


public interface EditDoorDecorationSerivce {

    public DoorDecoration patch(final UUID doorDecorationId, DoorDecorationPatchCommand doorDecorationRequest);

    public void delete(final UUID id);

}
