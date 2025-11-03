package com.omnibus.presentation.rest.door_decoration.service;

import java.util.List;

import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.DecorationAssets;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;

public interface DoorDecorationService {

    public DoorDecoration findDoorDecoration(final String doorDecorationId);

    public List<DoorDecoration> findAllDoorDecorations();

    public DoorDecoration patchDoorDecoration(final String doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest);

    public DoorDecoration createDoorDecoration(DoorDecorationRequest doorDecorationRequest);

    public DoorDecoration assets(DoorDecoration doorDecoration, DecorationAssets doorDecorationRequest);

    public void deleteDoorDecoration(final String id);

    public void deleteDoorDecorations();
}
