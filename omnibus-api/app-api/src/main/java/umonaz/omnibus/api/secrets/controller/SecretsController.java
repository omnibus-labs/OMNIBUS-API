package umonaz.omnibus.api.secrets.controller;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.secrets.request.SecretsRequest;
import umonaz.omnibus.api.secrets.response.SecretsResponse;
import umonaz.omnibus.api.secrets.swagger.SecretsControllerSwagger;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.secrets.facade.SecretsFacade;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.support.LoginUser;
import umonaz.omnibus.users.domain.model.entity.Users;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/secrets")
public class SecretsController implements SecretsControllerSwagger {

    private final SecretsFacade SecretFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<SecretsResponse>> requestFindAllSecrets(@LoginToken UUID userId) {
        return ApiEntity.ok(
                SecretFacade.findSecrets(userId).stream().map(SecretsResponse::of).toList());
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<SecretsResponse> requestCreateSecret(
            @Validated(Create.class) @RequestBody SecretsRequest SecretRequest,
            @LoginUser Users user
            ) {
        return ApiEntity.ok(SecretsResponse.of(SecretFacade.createSecrets(SecretRequest.toCommand(),user)));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<SecretsResponse> requestPatchSecret(
            @PathVariable(value = "id") final String id,
            @Validated(Patch.class) @RequestBody SecretsRequest SecretRequest,
            @LoginToken UUID userId) {
        return ApiEntity.ok(SecretsResponse.of(SecretFacade.patchSecrets(id, SecretRequest.toCommand(),userId)));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteSecret(@PathVariable(value = "id") final String id, @LoginToken UUID userId) {
        SecretFacade.deleteSecrets(id,userId);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

}
