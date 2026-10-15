package umonaz.omnibus.usercode.domain.model;

import lombok.Builder;

/** 미리보기(생성하기 / 다시 생성하기) 결과. 배정된 번호와 그 번호를 붙잡아 둔 hold 를 함께 돌려준다. */
@Builder
public record UserCodePreview(UserCodeHold hold, int remainingCount) {

    public UserCode userCode() {
        return hold.userCode();
    }
}
