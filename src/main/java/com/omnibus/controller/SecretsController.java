package com.omnibus.controller;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.controller.swagger.SecretsControllerSwagger;
import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.secrets.SecretsRequest;
import com.omnibus.dto.secrets.SecretsResponse;
import com.omnibus.facade.SecretsFacade;
import lombok.RequiredArgsConstructor;


import static com.omnibus.common.CrudGroup.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/secrets")
public class SecretsController implements SecretsControllerSwagger{
    
    private final SecretsFacade SecretFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<SecretsResponse>> requestFindAllSecrets(){
        return ApiEntity.ok(
            SecretFacade.findSecrets()
                           .stream()
                           .map(SecretsResponse::of)
                           .toList()
            );
    }

    @Override
    @RequestMapping(value = "/create-dummy", method=RequestMethod.GET)
    public ApiEntity<SecretsResponse> requestCreateDummySecret() {
        return ApiEntity.ok(
            SecretsResponse.of(SecretFacade.createDummySecrets())
        );
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<SecretsResponse> requestCreateSecret(@Validated(Create.class) @RequestBody SecretsRequest SecretRequest){
        return ApiEntity.ok(
            SecretsResponse.of(SecretFacade.createSecrets(SecretRequest))
        );
    }
    
    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<SecretsResponse> requestPatchSecret(@PathVariable(value = "id") final String id,@Validated(Patch.class) @RequestBody SecretsRequest SecretRequest){
        return ApiEntity.ok(
            SecretsResponse.of(SecretFacade.patchSecrets(id,SecretRequest))
        );
    }

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteSecret(@PathVariable(value = "id") final String id){
        SecretFacade.deleteSecrets(id);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    @Override
    @RequestMapping(value = "/reset", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteSecrets(){
        SecretFacade.deleteSecrets();
        return ApiEntity.ok("전체 삭제를 완료하였습니다.");
    }

}
