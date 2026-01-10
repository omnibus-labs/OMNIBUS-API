package umonaz.omnibus.client.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NiceAuthResponseBody(
    @JsonProperty("rsp_cd")
    String rspCd,

    @JsonProperty("result_cd")
    String resultCd,

    @JsonProperty("site_code")
    String siteCode,

    @JsonProperty("token_version_id")
    String tokenVersionId,

    @JsonProperty("token_val")
    String tokenVal,

    @JsonProperty("period")
    String period
) {
} 