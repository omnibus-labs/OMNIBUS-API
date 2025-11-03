package com.omnibus.infrastructure.impl.service.door_decoration.usecase;

import org.springframework.stereotype.Service;

import com.omnibus.application.door_decoration.RegisterDoorDecorationService;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.DecorationAssets;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegisterDoorDecorationUseCase implements RegisterDoorDecorationService{
    
    @Override
    public DoorDecoration execute(DoorDecoration doorDecoration, DecorationAssets doorDecorationRequest) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

}
