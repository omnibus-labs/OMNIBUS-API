package umonaz.omnibus.doodle.domain.policy;

import java.io.IOException;
import java.util.Arrays;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.file.UploadFile;

/**
 * 낙서로 받아 줄 수 있는 파일인지 판정한다.
 *
 * <p>피드와 MY DOOR 가 같은 판정을 지나가야 한다. 업로드 경로가 둘이라 한쪽에만 검사를 두면 다른 쪽이
 * 그대로 열린 문이 된다.
 */
public final class DoodleImagePolicy {

    /**
     * 낙서 PNG 한 장의 상한.
     *
     * <p>권장 크기({@code 500×833}) RGBA 로 export 하면 50~170KB 로 떨어진다. 정사각형이던 시절보다
     * 픽셀이 1.7 배라 그만큼 올라간 값이지만 상한은 그대로 둔다. 여전히 세 배 남짓 여유가 있어 촘촘한
     * 낙서까지 통과하고, 낙서 자리를 일반 이미지 업로드 통로로 쓰지 못하게 막는 선도 그대로다.
     */
    public static final long MAX_BYTES = 512 * 1024L;

    /**
     * PNG 파일 시그니처 8 바이트.
     *
     * <p>Content-Type 과 확장자는 클라이언트가 말하는 대로 믿는 값이라 판정 근거가 되지 못한다. 알파
     * 채널이 있어야 지운 자리로 문 배경이 비치는데, PNG 가 아닌 파일이 들어오면 그 자리가 검게 덮인다.
     */
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private DoodleImagePolicy() {}

    /** 낙서로 쓸 수 없는 파일이면 {@link DoodleInvalidImageException} 을 던진다. */
    public static void validate(final UploadFile image) {
        if (image.getSize() <= 0 || image.getSize() > MAX_BYTES) {
            throw new DoodleInvalidImageException();
        }
        if (!isPng(image)) {
            throw new DoodleInvalidImageException();
        }
    }

    private static boolean isPng(final UploadFile image) {
        try {
            final byte[] bytes = image.getBytes();
            return bytes.length >= PNG_SIGNATURE.length
                    && Arrays.equals(Arrays.copyOf(bytes, PNG_SIGNATURE.length), PNG_SIGNATURE);
        } catch (IOException e) {
            // 읽을 수 없는 파일은 낙서로도 쓸 수 없다. 원인을 나눠 봐야 앱이 할 일은 다시 올리는 것뿐이다.
            return false;
        }
    }

    // ponytail: 권장 비율(3:5, 500×833)은 재지 않는다. 재려면 ImageIO 로 헤더를 읽어야 하고,
    // 그러면 「비율이 어긋난 낙서」를 거절할지 통과시킬지 서버가 정해야 한다. 거절하면 예전 앱이
    // 올리던 정사각형 낙서가 그날로 막히고, 통과시키면 검사한 값을 쓰지 않는 코드만 남는다.
    // 비율이 어긋나도 저장은 성공하고 문 위에서 일그러져 보일 뿐이라, 고칠 자리는 클라이언트 export 다.
    // 서버가 판정해야 할 만큼 어긋난 낙서가 실제로 올라오면 그때 헤더 검사와 DOODLE-003 확장을 함께 더한다.
}
