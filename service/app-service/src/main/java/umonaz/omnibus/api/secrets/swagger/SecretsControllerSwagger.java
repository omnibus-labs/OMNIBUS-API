package umonaz.omnibus.api.secrets.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.secrets.request.SecretsRequest;
import umonaz.omnibus.api.secrets.response.SecretsResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.support.LoginUser;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "secrets", description = "비밀 API")
public interface SecretsControllerSwagger {

    @Operation(description = "모든 비밀을 불러옵니다", summary = "비밀 전체 조회")
    public ApiEntity<List<SecretsResponse>> requestFindAllSecrets(@Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "비밀을 패치합니다.", summary = "비밀 패치")
    public ApiEntity<SecretsResponse> requestPatchSecret(
            @ValidUUID final String id,
            SecretsRequest SecretRequest,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "비밀을 생성합니다.", summary = "비밀 생성")
    public ApiEntity<SecretsResponse> requestCreateSecret(
            SecretsRequest SecretRequest, @Parameter(hidden = true) @LoginUser Users user);

    @Operation(description = "비밀을 삭제합니다.", summary = "비밀 삭제")
    public ApiEntity<String> requestDeleteSecret(
            @ValidUUID final String id, @Parameter(hidden = true) @LoginToken UUID userId);
}
