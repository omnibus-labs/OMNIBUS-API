package com.omnibus.web.rest.doodles;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.doodles.facade.DoodlesFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infra.annotation.VDUD;
import com.omnibus.web.rest.doodles.dto.DoodlesRequest;
import com.omnibus.web.rest.doodles.dto.DoodlesResponse;
import com.omnibus.web.rest.doodles.dto.swagger.DoodlesControllerSwagger;
import com.omnibus.web.rest.door.MyDoorController;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;

@RestController
@RequestMapping(value = "/doodles")
@RequiredArgsConstructor
public class DoodlesController implements DoodlesControllerSwagger{

    private final DoodlesFacade doodlesFacade;

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.POST)
    public ApiEntity<DoodlesResponse> requestCreateDoodles(@PathVariable(value = "id") @VDUD String id ,@RequestBody DoodlesRequest doodlesRequest) {
        return ApiEntity.ok(DoodlesResponse.of(doodlesFacade.createDoodle(MyDoorController.TEST_USER_ID, id, doodlesRequest)));
    }
    
}
