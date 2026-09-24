package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 이미 지워진 전단지를 다시 지우려 할 때.
 *
 * <p>「없음」과 구분해 409 로 내린다. 두 사람이 같은 전단지를 두고 보상형 광고를 각각 보고 오면 나중에 도착한
 * 쪽이 이 응답을 받는다. 클라이언트는 문을 새로 고쳐 사라진 전단지를 화면에서 지우면 된다.
 */
public class DoorAdAlreadyDeletedException extends BusinessException {

    public DoorAdAlreadyDeletedException() {
        super(AdErrorCode.DOOR_AD_ALREADY_DELETED);
    }
}
