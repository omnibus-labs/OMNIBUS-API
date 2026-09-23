package umonaz.omnibus.client.kakao;

/**
 * 카카오 로컬 API 가 답을 주지 못한 경우.
 *
 * <p>「검색 결과가 없다」와는 다르다. 결과 없음은 정상 응답이라 빈 목록으로 돌아가고, 이 예외는 부를 수 없었거나 답이 오류였음을 뜻한다. 부르는 쪽이 200
 * 과 5xx 를 가르는 기준이 이 구분이다.
 *
 * <p>원인 예외를 사슬로 달지 않는다. {@code HttpClientErrorException} 의 메시지에는 카카오가 돌려준 응답 본문이 그대로 붙어 있어, 사슬을
 * 달면 그 문자열이 로그와 스택트레이스를 타고 흐른다. 상태 코드는 던지는 자리에서 따로 적는다.
 */
public final class KakaoLocalApiException extends RuntimeException {

    public KakaoLocalApiException(final String message) {
        super(message);
    }
}
