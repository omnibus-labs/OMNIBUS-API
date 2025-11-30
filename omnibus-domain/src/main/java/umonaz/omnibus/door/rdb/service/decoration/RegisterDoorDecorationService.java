package umonaz.omnibus.door.rdb.service.decoration;

import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationCommand;

public interface RegisterDoorDecorationService {

    public DoorDecoration execute(DoorDecorationCommand doorDecorationRequest);

}
