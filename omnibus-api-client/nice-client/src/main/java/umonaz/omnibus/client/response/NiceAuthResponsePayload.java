package umonaz.omnibus.client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NiceAuthResponsePayload(
    @JsonProperty("dataBody")
    NiceAuthResponseBody dataBody
) {
} 
