package com.omnibus.application.door.decoration;

import java.util.UUID;

import com.omnibus.domain.door.decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;

public interface EditDoorDecorationSerivce {

    public DoorDecoration patch(final UUID doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest);

    public void delete(final UUID id);

}
