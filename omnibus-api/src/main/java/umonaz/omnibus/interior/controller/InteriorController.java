package umonaz.omnibus.interior.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.global.response.ApiEntity;
import umonaz.omnibus.interior.facade.InteriorFacade;
import umonaz.omnibus.interior.request.InteriorPatchRequest;
import umonaz.omnibus.interior.request.InteriorRequest;
import umonaz.omnibus.interior.request.OptionRequest;
import umonaz.omnibus.interior.response.InteriorResponse;
import umonaz.omnibus.interior.response.ListInteriorResponse;
import umonaz.omnibus.interior.swagger.InteriorControllerSwagger;

import org.springframework.web.bind.annotation.RequestMethod;
import static umonaz.omnibus.global.group.CrudGroup.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/interior")
public class InteriorController implements InteriorControllerSwagger {

    private final InteriorFacade interiorFacade;

    @Override
    @RequestMapping(method= RequestMethod.GET)
    public ApiEntity<ListInteriorResponse> requestFindAllInteriors() {
        return ApiEntity.ok(ListInteriorResponse.of(interiorFacade.findInteriors()));
    }

    @Override
    @RequestMapping(method= RequestMethod.POST)
    public ApiEntity<InteriorResponse> requestCreateInterior(@RequestBody @Validated(Create.class) InteriorRequest interiorRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.createInterior(interiorRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/option/{id}",method= RequestMethod.POST)
    public ApiEntity<InteriorResponse> requestCreateOptionForInterior(@VDUD @PathVariable(value = "id") String id,@RequestBody @Validated(Create.class) OptionRequest optionRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.createOptionForInterior(id,optionRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/{id}",method= RequestMethod.PATCH)
    public ApiEntity<InteriorResponse> requestPatchInterior( @VDUD @PathVariable("id") String id,@RequestBody @Validated(Patch.class) InteriorPatchRequest interiorPatchRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.patchInterior(id, interiorPatchRequest.toCommand())));
    }


    
}
