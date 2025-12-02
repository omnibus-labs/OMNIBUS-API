package umonaz.omnibus.door.rdb.service.decoration;

import java.util.Collection;
import java.util.UUID;

public interface FindDoorDecorationService {

    boolean execute(final UUID doorDecorationId);

    boolean execute(final Collection<UUID> doorDecorationIds);
} 
