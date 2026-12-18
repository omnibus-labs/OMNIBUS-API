package umonaz.omnibus.client.admob;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AdMobVerifierKeysResponse(List<Key> keys) {

    public AdMobVerifierKeysResponse {
        keys = Objects.isNull(keys) ? Collections.emptyList() : List.copyOf(keys);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Key(Long keyId, String base64) {}
}
