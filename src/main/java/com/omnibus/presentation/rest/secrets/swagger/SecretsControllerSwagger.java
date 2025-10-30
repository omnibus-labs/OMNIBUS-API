package com.omnibus.presentation.rest.secrets.swagger;

import java.util.List;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.presentation.rest.secrets.dto.SecretsRequest;
import com.omnibus.presentation.rest.secrets.dto.SecretsResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "secrets", description = "비밀 API")
public interface SecretsControllerSwagger {

    @Operation(description = "모든 비밀을 불러옵니다", summary = "비밀 전체 조회")
    public ApiEntity<List<SecretsResponse>> requestFindAllSecrets();

    @Operation(description = "임의의 비밀 더미데이터를 만듭니다.", summary = "비밀 더미데이터 생성")
    public ApiEntity<SecretsResponse> requestCreateDummySecret();

    @Operation(description = "비밀을 패치합니다.", summary = "비밀 패치")
    public ApiEntity<SecretsResponse> requestPatchSecret(final String id,SecretsRequest SecretRequest);

    @Operation(description = "비밀을 생성합니다.", summary = "비밀 생성")
    public ApiEntity<SecretsResponse> requestCreateSecret(SecretsRequest SecretRequest);

    @Operation(description = "비밀을 삭제합니다.", summary = "비밀 삭제")
    public ApiEntity<String> requestDeleteSecret(final String id);

    @Operation(description = "비밀을 전부 삭제합니다.", summary = "비밀 전부 삭제")
    public ApiEntity<String> requestDeleteSecrets();

}
