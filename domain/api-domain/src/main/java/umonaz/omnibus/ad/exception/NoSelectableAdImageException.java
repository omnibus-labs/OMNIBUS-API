package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 부착할 수 있는 전단지 이미지가 카탈로그에 하나도 없을 때.
 *
 * <p>시드가 돌지 않았거나 운영자가 이미지를 전부 내린 상태다. 사용자 요청 경로에서는 나오지 않고 배치에서만
 * 나오며, 배치는 이 예외를 잡아 로그만 남기고 그 회차를 건너뛴다.
 */
public class NoSelectableAdImageException extends BusinessException {

    public NoSelectableAdImageException() {
        super(AdErrorCode.NO_SELECTABLE_AD_IMAGE);
    }
}
