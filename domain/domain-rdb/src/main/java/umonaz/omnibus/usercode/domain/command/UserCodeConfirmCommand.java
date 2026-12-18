package umonaz.omnibus.usercode.domain.command;

import java.util.UUID;
import lombok.Builder;

@Builder
public record UserCodeConfirmCommand(UUID holdId, String userCode) {}
