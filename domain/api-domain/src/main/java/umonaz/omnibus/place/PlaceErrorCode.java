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
    SEARCH_UNAVAILABLE("PLACE-001", "주소 검색에 실패했습니다. 잠시 후 다시 시도해 주세요.", HttpStatus.SERVICE_UNAVAILABLE);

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
