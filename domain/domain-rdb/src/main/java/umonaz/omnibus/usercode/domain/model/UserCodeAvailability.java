package umonaz.omnibus.usercode.domain.model;

import lombok.Builder;

@Builder
public record UserCodeAvailability(String prefix, boolean available, int remainingCount) {}
