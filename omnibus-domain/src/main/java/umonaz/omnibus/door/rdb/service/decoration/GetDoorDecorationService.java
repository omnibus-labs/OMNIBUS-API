package umonaz.omnibus.door.rdb.service.decoration;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;


public interface GetDoorDecorationService {

    public List<DoorDecoration> execute();

    public List<DoorDecoration> execute(final Collection<UUID> ids);

    public <T extends DoorDecoration> List<T> execute(final Collection<UUID> ids, Class<T> classInstance);

    public DoorDecoration execute(final UUID doorDecorationId);

    public <T extends DoorDecoration> T execute(final UUID doorDecorationId, Class<T> classInstance);

}
