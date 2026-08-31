package umonaz.omnibus.decoration.port.in;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;

public interface GetDoorDecorationService {

    public List<DoorDecoration> execute();

    public List<DoorDecoration> execute(final Collection<UUID> ids);

    public <T extends DoorDecoration> List<T> execute(final Collection<UUID> ids, Class<T> classInstance);

    public DoorDecoration execute(final UUID doorDecorationId);

    public <T extends DoorDecoration> T execute(final UUID doorDecorationId, Class<T> classInstance);

    public <T extends DoorDecoration> Optional<T> executeByName(final String name, final Class<T> classInstance);
}
