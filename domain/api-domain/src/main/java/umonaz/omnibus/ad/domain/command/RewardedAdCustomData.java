package umonaz.omnibus.ad.domain.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;

/**
 * 앱이 보상형 광고를 띄울 때 SSV 옵션에 실어 보내는 {@code custom_data}.
 *
 * <p>{@code {"doorAdId":"<uuid>","deleteSource":"MY_DOOR|FEED"}} — Google 은 이 문자열을 건드리지 않고
 * 콜백에 그대로 돌려준다. 그래서 이 값이 「앱이 광고를 <b>띄울 때</b> 지목한 전단지」의 유일한 증거가 된다.
 * 삭제 요청이 나중에 다른 전단지를 가리키면 그 리워드로는 지울 수 없다.
 *
 * <p>파싱을 도메인에 두는 것은 이 JSON 의 모양 자체가 앱·서버가 합의한 계약이기 때문이다. 필드 이름이 바뀌면
 * 광고 흐름 전체가 바뀌는 값이라, 어느 계층의 사정으로도 흔들리지 않는 자리에 둔다.
 *
 * <p><b>깨진 값에 예외를 던지지 않는다.</b> 이 값은 콜백을 처리하는 도중에 읽히는데, 콜백은 Google 이 보내고
 * 우리가 되돌려 줄 수 없는 사건이다. 파싱 실패로 콜백을 거절하면 Google 은 영영 재시도하고 기록은 남지 않는다.
 * 비어 있는 결과로 돌려주면 그 리워드는 삭제 가드의 대상 확인(AD-008)에서 걸려 쓸 수 없다 — 안전한 쪽으로
 * 자연히 떨어진다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RewardedAdCustomData(UUID doorAdId, DeleteSource deleteSource) {

    /**
     * 파싱 전용 매퍼.
     *
     * <p>스프링의 공용 매퍼를 주입받지 않는 것은 이 파싱이 <b>남이 준 문자열</b>을 다루기 때문이다. 공용 매퍼는
     * API 응답 설정을 따라 언제든 바뀔 수 있고, 그 변경이 이 계약의 해석까지 조용히 바꾸면 안 된다.
     */
    private static final ObjectMapper OBJECT_MAPPER =
            new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final RewardedAdCustomData EMPTY = new RewardedAdCustomData(null, null);

    public static RewardedAdCustomData empty() {
        return EMPTY;
    }

    /** 값이 없거나 형식이 다르면 빈 것으로 돌려준다. */
    public static RewardedAdCustomData parse(final String json) {
        if (Objects.isNull(json) || json.isBlank()) {
            return EMPTY;
        }
        try {
            final Raw raw = OBJECT_MAPPER.readValue(json, Raw.class);
            return new RewardedAdCustomData(toDoorAdId(raw.doorAdId()), toDeleteSource(raw.deleteSource()));
        } catch (final Exception e) {
            return EMPTY;
        }
    }

    private static UUID toDoorAdId(final String value) {
        if (Objects.isNull(value) || value.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value.trim());
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    private static DeleteSource toDeleteSource(final String value) {
        if (Objects.isNull(value) || value.isBlank()) {
            return null;
        }
        try {
            return DeleteSource.valueOf(value.trim().toUpperCase());
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    /** 원문 그대로의 형태. 값 변환은 바깥에서 하고, 여기서는 Jackson 이 읽을 수 있는 모양만 맞춘다. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Raw(String doorAdId, String deleteSource) {}
}
