package umonaz.omnibus.decoration.port.in;

import java.util.UUID;

import umonaz.omnibus.decoration.domain.command.DoorDecorationPatchCommand;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;


public interface EditDoorDecorationSerivce {

    public DoorDecoration patch(final UUID doorDecorationId, DoorDecorationPatchCommand doorDecorationRequest);

    public void delete(final UUID id);

}
