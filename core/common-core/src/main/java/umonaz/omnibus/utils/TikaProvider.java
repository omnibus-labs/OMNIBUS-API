package umonaz.omnibus.utils;

import org.apache.tika.Tika;

/**
 * 업로드된 파일의 실제 MIME 타입을 파일 내용으로 판정한다.
 *
 * <p>multipart 의 {@code Content-Type} 헤더는 클라이언트가 적어 보내는 값이라 판정 근거가 되지 못한다. 그 값을 그대로 저장하면 조회 응답의 헤더로
 * 되돌아 나가므로, {@code text/html} 을 적어 올린 파일이 서비스 도메인에서 그대로 렌더링된다. 세션 쿠키가 같은 도메인에 있는 이상 이는 저장형 XSS 다.
 *
 * <p>그래서 판정은 헤더가 아니라 파일 앞머리의 매직 바이트로 한다. 낙서가 {@code DoodleImagePolicy} 에서 PNG 시그니처를 직접 확인하는 것과 같은
 * 이유이며, 여기서는 허용 형식이 PNG 하나가 아니라 이미지 전반이라 이미 들어와 있는 Tika 를 쓴다.
 */
public final class TikaProvider {

    private static final Tika TIKA = new Tika();

    /** 판정에 실패했을 때 돌려주는 값. 어떤 이미지 타입과도 겹치지 않아 그대로 거절된다. */
    public static final String UNKNOWN_MIME = "application/octet-stream";

    private TikaProvider() {}

    /**
     * 파일 내용으로 MIME 타입을 판정한다.
     *
     * <p>판정할 수 없으면 {@link #UNKNOWN_MIME} 이다. 원인을 나눠 봐야 호출자가 할 일은 거절 하나뿐이라 예외로 올리지 않는다.
     */
    public static String detect(final byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return UNKNOWN_MIME;
        }
        final String detected = TIKA.detect(bytes);
        return detected == null ? UNKNOWN_MIME : detected;
    }
}
