package com.omnibus.presentation.rest.interior;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.omnibus.application.interior.facade.InteriorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import com.omnibus.presentation.rest.interior.dto.request.InteriorPatchRequest;
import com.omnibus.presentation.rest.interior.dto.request.InteriorRequest;
import com.omnibus.presentation.rest.interior.dto.request.OptionRequest;
import com.omnibus.presentation.rest.interior.dto.response.InteriorResponse;
import com.omnibus.presentation.rest.interior.dto.response.ListInteriorResponse;
import com.omnibus.presentation.rest.interior.swagger.InteriorControllerSwagger;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;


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
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.createInterior(interiorRequest)));
    }

    @Override
    @RequestMapping(value = "/option/{id}",method= RequestMethod.POST)
    public ApiEntity<InteriorResponse> requestCreateOptionForInterior(@VDUD @PathVariable(value = "id") String id,@RequestBody @Validated(Create.class) OptionRequest optionRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.createOptionForInterior(id,optionRequest)));
    }

    @Override
    @RequestMapping(value = "/{id}",method= RequestMethod.PATCH)
    public ApiEntity<InteriorResponse> requestPatchInterior( @VDUD @PathVariable("id") String id,@RequestBody @Validated(Patch.class) InteriorPatchRequest interiorPatchRequest) {
        return ApiEntity.ok(InteriorResponse.of(interiorFacade.patchInterior(id, interiorPatchRequest)));
    }


    
}
