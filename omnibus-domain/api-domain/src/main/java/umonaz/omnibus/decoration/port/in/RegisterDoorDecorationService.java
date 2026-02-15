package umonaz.omnibus.decoration.port.in;

import umonaz.omnibus.decoration.domain.command.DoorDecorationCommand;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;

public interface RegisterDoorDecorationService {

    public DoorDecoration execute(DoorDecorationCommand doorDecorationRequest);

}
