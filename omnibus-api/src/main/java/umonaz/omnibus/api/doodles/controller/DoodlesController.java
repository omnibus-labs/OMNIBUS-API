package umonaz.omnibus.api.doodles.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.doodles.request.DoodlesRequest;
import umonaz.omnibus.api.doodles.response.DoodlesResponse;
import umonaz.omnibus.api.doodles.swagger.DoodlesControllerSwagger;
import umonaz.omnibus.api.door.controller.MyDoorController;
import umonaz.omnibus.doodle.facade.DoodleFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

import org.springframework.web.bind.annotation.RequestMethod;

@RestController
@RequestMapping(value = "/doodles")
@RequiredArgsConstructor
public class DoodlesController implements DoodlesControllerSwagger{

    private final DoodleFacade doodlesFacade;

    @Override
    @RequestMapping(value = "/{userId}", method=RequestMethod.POST)
    public ApiEntity<DoodlesResponse> requestCreateDoodles(@PathVariable(value = "userId") @ValidUUID String id ,@RequestBody DoodlesRequest doodlesRequest) {
        return ApiEntity.ok(DoodlesResponse.of(doodlesFacade.createDoodle(MyDoorController.TEST_USER_ID, id, doodlesRequest.toCommand())));
    }
    
}
