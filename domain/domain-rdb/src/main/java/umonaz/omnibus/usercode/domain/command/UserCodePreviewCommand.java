package umonaz.omnibus.usercode.domain.command;

import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UserCodePreviewCommand(String prefix, Set<Integer> excludeSuffixes, UUID previousHoldId) {}
