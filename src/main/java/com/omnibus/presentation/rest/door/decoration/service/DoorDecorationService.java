package com.omnibus.presentation.rest.door.decoration.service;

import java.util.Collection;
import java.util.List;

import com.omnibus.domain.door.decoration.DoorDecoration;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationRequest;

public interface DoorDecorationService {

    public DoorDecoration findDoorDecoration(final String doorDecorationId);

    public List<DoorDecoration> findDoorDecorations(final Collection<String> doorDecorationIds);

    public <T extends DoorDecoration> List<T> findDoorDecorations(final Collection<String> doorDecorationIds, Class<T> classInstance);

    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance);

    public List<DoorDecoration> findDoorDecorations();
    
    public DoorDecoration patchDoorDecoration(final String doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest);

    public DoorDecoration createDoorDecoration(DoorDecorationRequest doorDecorationRequest);

    public void deleteDoorDecoration(final String doorDecorationId);
}
