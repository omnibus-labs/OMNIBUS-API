package com.omnibus.application.door_decoration;

import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.DecorationAssets;

public interface RegisterDoorDecorationService {

    public DoorDecoration execute(DoorDecoration doorDecoration, DecorationAssets doorDecorationRequest);
}
