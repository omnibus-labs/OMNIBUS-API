package umonaz.omnibus.place;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

/**
 * 빈소 위치 검색 에러 코드.
 *
 * <p>「검색 결과가 없다」에는 코드를 두지 않는다. 결과 없음은 정상 응답이라 빈 배열로 내려간다. 없는 것을 오류로 만들면 앱이 「검색에 실패했다」와
 * 「그런 곳이 없다」를 같은 화면으로 그리게 된다.
 *
 * <p>검색어가 비었거나 너무 긴 경우도 코드를 두지 않는다. 요청 형태만 보고 판정할 수 있어 컨트롤러의 Bean Validation 이 400 으로 막는다.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum PlaceErrorCode implements ErrorCode {
    /**
     * 카카오 로컬 API 를 부를 수 없었다.
     *
     * <p>500 이 아니라 503 이다. 우리 서버의 결함이 아니라 밖의 사정이고, 잠시 후 다시 부르면 될 수 있다는 뜻을 상태 코드가 담는다. 500 을
     * 받으면 앱은 「서버 장애」로 보고 재시도를 포기한다.
     *
     * <p>사유를 나누지 않는다. 카카오 4xx·5xx·타임아웃 중 무엇이었는지는 앱이 할 수 있는 일을 바꾸지 못하고, 나누면 그 구분이 밖의 응답을
     * 그대로 비추는 통로가 된다.
     */
    SEARCH_UNAVAILABLE("PLACE-001", "주소 검색에 실패했습니다. 잠시 후 다시 시도해 주세요.", HttpStatus.SERVICE_UNAVAILABLE),

    /**
     * 한 사람이 정해진 시간 안에 너무 많이 불렀다.
     *
     * <p>403 이 아니라 429 다. 권한이 없어서가 아니라 지금이 아니어서 막힌 것이고, 앱이 기다렸다 다시 부르면 된다는 뜻을 상태 코드가 담는다.
     *
     * <p>남은 횟수나 다시 부를 수 있는 시각을 응답에 싣지 않는다. 상한을 정확히 알려 주면 그 선에 딱 맞춰 계속 긁는 것이 쉬워지고, 앱은 검색어를
     * 조금 천천히 보내면 되지 몇 초 뒤인지까지 알 필요가 없다.
     */
    SEARCH_RATE_LIMIT_EXCEEDED("PLACE-002", "주소 검색 요청이 너무 잦습니다. 잠시 후 다시 시도해 주세요.", HttpStatus.TOO_MANY_REQUESTS);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
        return this.code;
    }

    @Override
    public String message() {
        return this.message;
    }

    @Override
    public HttpStatus httpStatus() {
        return this.httpStatus;
    }
}
