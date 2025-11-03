package com.omnibus.application.door_decoration;

import java.util.Collection;
import java.util.List;

import com.omnibus.domain.door_decoration.DoorDecoration;

public interface GetDoorDecorationService {

    public DoorDecoration execute(final String doorDecorationId);

    public List<DoorDecoration> execute();

    public List<DoorDecoration> execute(final Collection<String> ids);

    public <T extends DoorDecoration> T execute(final String doorDecorationId, Class<T> classInstance);
   
    public <T extends DoorDecoration> List<T> findDoorDecorations(final Collection<String> ids, Class<T> classInstance);

}
