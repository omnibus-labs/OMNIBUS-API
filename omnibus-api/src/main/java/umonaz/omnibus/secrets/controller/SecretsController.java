package umonaz.omnibus.secrets.controller;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import static umonaz.omnibus.global.group.CrudGroup.*;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.global.response.ApiEntity;
import umonaz.omnibus.secrets.facade.SecretsFacade;
import umonaz.omnibus.secrets.request.SecretsRequest;
import umonaz.omnibus.secrets.response.SecretsResponse;
import umonaz.omnibus.secrets.swagger.SecretsControllerSwagger;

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
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<SecretsResponse> requestCreateSecret(@Validated(Create.class) @RequestBody SecretsRequest SecretRequest){
        return ApiEntity.ok(
            SecretsResponse.of(SecretFacade.createSecrets(SecretRequest.toCommand()))
        );
    }
    
    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<SecretsResponse> requestPatchSecret(@PathVariable(value = "id") final String id,@Validated(Patch.class) @RequestBody SecretsRequest SecretRequest){
        return ApiEntity.ok(
            SecretsResponse.of(SecretFacade.patchSecrets(id,SecretRequest.toCommand()))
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
