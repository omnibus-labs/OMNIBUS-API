package umonaz.omnibus.event;

import java.time.LocalDateTime;
import java.util.UUID;
import umonaz.omnibus.event.common.Event;

public record NewsPublishedEvent(UUID newsId, String title, LocalDateTime publishedAt) implements Event {}
