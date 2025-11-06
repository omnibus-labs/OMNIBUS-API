package com.omnibus.application.door_decoration;

import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;

public interface RegisterDoorDecorationService {

    public DoorDecoration execute(DoorDecorationRequest doorDecorationRequest);

}
