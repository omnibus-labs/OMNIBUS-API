package umonaz.omnibus.client.request.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record NiceAuthRequestHeader(
        // 이용언어 : ko, en, cn … 등
        @JsonProperty("CNTY_CD") String cntyCD) {}
