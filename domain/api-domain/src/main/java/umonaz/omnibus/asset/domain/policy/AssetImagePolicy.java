package umonaz.omnibus.asset.domain.policy;

import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.file.UploadFile;

/**
 * 자산으로 받아 줄 수 있는 파일인지 판정한다.
 *
 * <p>업로드 통로는 {@code POST /api/asset/upload} 하나지만, 여기를 통과한 자산은 프로필 이미지·비밀·포스트잇 어디에나 붙는다. 붙이는 쪽에서
 * 각자 검사하면 한 곳만 빠져도 나머지가 함께 열린다. 그래서 판정은 들어오는 문 한 곳에 둔다.
 *
 * <p>낙서는 별도 통로({@code DoodleImagePolicy})로 들어오고 PNG 만 받으므로 이 정책을 지나지 않는다. 두 정책 모두 요청 헤더가 아니라 파일
 * 내용으로 판정한다는 점은 같다.
 */
public final class AssetImagePolicy {

    private static final String IMAGE_MIME_PREFIX = "image/";

    /**
     * 이미지로 판정되지만 받지 않는 형식.
     *
     * <p>SVG 는 XML 문서다. {@code <script>} 를 품을 수 있고, 브라우저가 {@code image/svg+xml} 로 직접 열면 그 스크립트가
     * 우리 도메인에서 실행된다. 판정기가 「이미지」라고 답하는 것과 「안전하게 그릴 수 있다」는 것은 다른 얘기다.
     *
     * <p>조회 응답에 {@code Content-Security-Policy: default-src 'none'; sandbox} 를 달아 두었으므로 실행은 그쪽에서도
     * 막힌다. 그래도 여기서 거르는 이유는, 헤더 하나가 빠지거나 자산이 다른 경로로 나가게 되는 날 방어가 통째로 사라지기 때문이다. 서비스에 SVG 업로드가
     * 필요해지면 그때 살균기를 붙이고 이 목록에서 뺀다.
     */
    private static final String SVG_MIME = "image/svg+xml";

    private AssetImagePolicy() {}

    /**
     * 이미지가 아닌 파일이면 {@link AssetNotImageException} 을 던진다.
     *
     * <p>{@code file.contentType()} 은 {@code MultipartImageFile} 이 파일 내용으로 판정해 둔 값이다. 요청 헤더를 다시 보지
     * 않는 이유가 여기에 있다 — 헤더는 이 시점에 이미 버려졌다.
     */
    public static void validate(final UploadFile file) {
        if (file.getSize() <= 0) {
            throw new AssetNotImageException();
        }
        final String contentType = file.contentType();
        if (contentType == null || !contentType.startsWith(IMAGE_MIME_PREFIX)) {
            throw new AssetNotImageException();
        }
        if (contentType.startsWith(SVG_MIME)) {
            throw new AssetNotImageException();
        }
    }
}
