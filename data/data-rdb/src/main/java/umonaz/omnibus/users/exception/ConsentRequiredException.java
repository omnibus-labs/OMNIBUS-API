package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 필수 동의(이용약관·개인정보) 없이 가입을 시도한 경우.
 *
 * <p>컨트롤러의 Bean Validation 이 1차로 막지만, 서비스를 직접 호출하는 경로에서도 규칙이 유지되도록 UseCase 에서 한 번 더 검증한다.
 */
public final class ConsentRequiredException extends BusinessException {

    public ConsentRequiredException() {
        super(UserErrorCode.CONSENT_REQUIRED);
    }
}
