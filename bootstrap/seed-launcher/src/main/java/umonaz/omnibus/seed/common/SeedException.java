package umonaz.omnibus.seed.common;

/**
 * 시드 실행이 더 진행될 수 없을 때 던진다.
 *
 * <p>시드는 HTTP 응답이 없는 배치성 실행기라 ErrorCode/HttpStatus 를 갖는 BusinessException 대신 이 예외를 쓴다. 던지면 SpringApplication 이 종료 코드와 함께
 * 죽는다.
 */
public class SeedException extends RuntimeException {

    public SeedException(final String message) {
        super(message);
    }

    public SeedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
