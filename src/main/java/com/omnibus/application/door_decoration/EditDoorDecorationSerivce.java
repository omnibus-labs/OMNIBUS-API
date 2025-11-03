package com.omnibus.application.door_decoration;

import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;

public interface EditDoorDecorationSerivce {

    public DoorDecoration patch(final String doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest);

    public void delete(final String id);

    public void delete();
}
