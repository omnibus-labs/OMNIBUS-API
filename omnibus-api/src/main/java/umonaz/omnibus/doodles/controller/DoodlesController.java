package umonaz.omnibus.doodles.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodles.facade.DoodlesFacade;
import umonaz.omnibus.doodles.request.DoodlesRequest;
import umonaz.omnibus.doodles.response.DoodlesResponse;
import umonaz.omnibus.doodles.swagger.DoodlesControllerSwagger;
import umonaz.omnibus.door.controller.MyDoorController;
import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.global.response.ApiEntity;

import org.springframework.web.bind.annotation.RequestMethod;

@RestController
@RequestMapping(value = "/doodles")
@RequiredArgsConstructor
public class DoodlesController implements DoodlesControllerSwagger{

    private final DoodlesFacade doodlesFacade;

    @Override
    @RequestMapping(value = "/{userId}", method=RequestMethod.POST)
    public ApiEntity<DoodlesResponse> requestCreateDoodles(@PathVariable(value = "id") @VDUD String id ,@RequestBody DoodlesRequest doodlesRequest) {
        return ApiEntity.ok(DoodlesResponse.of(doodlesFacade.createDoodle(MyDoorController.TEST_USER_ID, id, doodlesRequest.toCommand())));
    }
    
}
