package umonaz.omnibus.client.admob;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Google 이 내려주는 SSV 공개키 목록.
 *
 * <p>{@code {"keys":[{"keyId":3335741209,"pem":"-----BEGIN PUBLIC KEY-----...","base64":"MFkwEwYHKo..."}]}}
 *
 * <p>{@code pem} 대신 {@code base64} 를 쓴다. 둘은 같은 키의 다른 표현이고, {@code base64} 는 X.509
 * SubjectPublicKeyInfo 를 그대로 담고 있어 {@code KeyFactory} 에 바로 넣을 수 있다. PEM 은 머리말·꼬리말과
 * 줄바꿈을 우리가 벗겨 내야 하는데, 그 벗겨 내는 코드가 형식이 조금만 달라져도 조용히 틀린다.
 *
 * <p>모르는 필드는 무시한다. Google 이 필드를 더하는 날 역직렬화가 통째로 실패해 검증이 멈추면,
 * 그날부터 모든 전단지 삭제가 막힌다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AdMobVerifierKeysResponse(List<Key> keys) {

    public AdMobVerifierKeysResponse {
        keys = Objects.isNull(keys) ? Collections.emptyList() : List.copyOf(keys);
    }

    /**
     * 공개키 한 개.
     *
     * @param keyId 콜백의 {@code key_id} 와 맞춰 보는 값
     * @param base64 X.509 SubjectPublicKeyInfo 를 base64 로 적은 것
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Key(Long keyId, String base64) {}
}
