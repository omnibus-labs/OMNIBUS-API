package umonaz.omnibus.event;

import lombok.Builder;
import umonaz.omnibus.event.common.Event;

@Builder
public record DeleteImageEvent(String fileName) implements Event {}
