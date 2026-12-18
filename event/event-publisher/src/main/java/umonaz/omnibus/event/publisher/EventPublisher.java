package umonaz.omnibus.event.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import umonaz.omnibus.event.annotation.Publisher;
import umonaz.omnibus.event.common.Event;

@Publisher
@RequiredArgsConstructor
public class EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publish(Event event) {
        applicationEventPublisher.publishEvent(event);
    }
}
