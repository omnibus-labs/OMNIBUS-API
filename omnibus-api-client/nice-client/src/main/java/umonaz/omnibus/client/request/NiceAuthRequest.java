package umonaz.omnibus.client.request;

import java.util.Map;

import lombok.Builder;
import umonaz.omnibus.client.request.payload.NiceAuthRequestPayload;

@Builder
public record NiceAuthRequest(
    Map<String, String> header,
    NiceAuthRequestPayload body
) {
} 
