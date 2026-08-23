package umonaz.omnibus.usercode.domain.command;

import java.util.UUID;
import lombok.Builder;

/**
 * 확정 요청.
 *
 * @param holdId 미리보기에서 받은 hold ID
 * @param userCode 화면에 보였던 고유번호. hold 와 일치해야 확정된다.
 */
@Builder
public record UserCodeConfirmCommand(UUID holdId, String userCode) {}
