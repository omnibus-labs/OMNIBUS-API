package umonaz.omnibus.usercode.domain.model;

import lombok.Builder;

/** prefix 가용성 조회 결과. */
@Builder
public record UserCodeAvailability(String prefix, boolean available, int remainingCount) {}
