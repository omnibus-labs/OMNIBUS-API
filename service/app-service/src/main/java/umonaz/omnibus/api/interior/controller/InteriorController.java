package umonaz.omnibus.api.interior.controller;

import static umonaz.omnibus.common.CrudGroup.*;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.interior.request.InteriorPatchRequest;
import umonaz.omnibus.api.interior.request.InteriorRequest;
import umonaz.omnibus.api.interior.request.OptionRequest;
import umonaz.omnibus.api.interior.response.InteriorResponse;
import umonaz.omnibus.api.interior.response.ListInteriorResponse;
import umonaz.omnibus.api.interior.swagger.InteriorControllerSwagger;
import umonaz.omnibus.interior.facade.InteriorFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/interior")
public class InteriorController implements InteriorControllerSwagger {

    private final InteriorFacade interiorFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<ListInteriorResponse> requestFindAllInteriors() {
        return ApiEntity.ok(ListInteriorResponse.of(interiorFacade.findInteriors()));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<InteriorResponse> requestCreateInterior(
            @RequestBody @Validated(Create.class) InteriorRequest interiorRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.createInterior(interiorRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/option/{id}", method = RequestMethod.POST)
    public ApiEntity<InteriorResponse> requestCreateOptionForInterior(
            @ValidUUID @PathVariable(value = "id") String id,
            @RequestBody @Validated(Create.class) OptionRequest optionRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.createOptionForInterior(id, optionRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<InteriorResponse> requestPatchInterior(
            @ValidUUID @PathVariable("id") String id,
            @RequestBody @Validated(Patch.class) InteriorPatchRequest interiorPatchRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.patchInterior(id, interiorPatchRequest.toCommand())));
    }
}
