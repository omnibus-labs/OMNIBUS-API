package umonaz.omnibus.client.request.payload;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import umonaz.omnibus.client.request.data.NiceAuthRequestBody;
import umonaz.omnibus.client.request.data.NiceAuthRequestHeader;

@Builder
public record NiceAuthRequestPayload(
    @JsonProperty("dataHeader")
    NiceAuthRequestHeader dataHeader,

    @JsonProperty("dataBody")
    NiceAuthRequestBody dataBody
) {
}
