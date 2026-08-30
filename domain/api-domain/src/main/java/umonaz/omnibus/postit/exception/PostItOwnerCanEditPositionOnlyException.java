package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 문 주인이 자기 문에 붙은 남의 포스트잇에서 위치 밖의 값을 고치려 할 때.
 *
 * <p>문 주인이 만질 수 있는 것은 「어디에 붙어 있는가」뿐이다. 내용·색·공개 범위·가림 구간은 쓴 사람의
 * 것이라, 문 주인이 고칠 수 있으면 남의 말을 대신 바꿔 쓰는 셈이 된다.
 */
public class PostItOwnerCanEditPositionOnlyException extends BusinessException {

    public PostItOwnerCanEditPositionOnlyException() {
        super(PostItErrorCode.OWNER_CAN_EDIT_POSITION_ONLY);
    }
}
