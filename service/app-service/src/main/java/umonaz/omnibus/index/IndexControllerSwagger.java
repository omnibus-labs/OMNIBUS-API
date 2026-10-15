package umonaz.omnibus.index;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.index.dto.IndexResponse;
import umonaz.omnibus.response.ApiEntity;

@Tag(name = "index", description = "인덱스 API")
public interface IndexControllerSwagger {

    @Operation(description = "사용자가 다른 사용자를 검색합니다", summary = "사용자 검색")
    public ApiEntity<IndexResponse> search(final String userCode);
}
