package umonaz.omnibus.usercode.domain.model;

import lombok.Builder;

@Builder
public record UserCodePreview(UserCodeHold hold, int remainingCount) {

    public UserCode userCode() {
        return hold.userCode();
    }
}
