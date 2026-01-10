package umonaz.omnibus.client.request.data;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;

@Builder
public record NiceAuthRequestBody(
    @JsonProperty("req_dtim")
    String reqDtim,

    @JsonProperty("req_no")
    String reqNo,

    @JsonProperty("enc_mode")
    String encMode
) {
} 