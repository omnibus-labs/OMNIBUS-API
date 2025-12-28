package umonaz.omnibus.event.publisher;

import org.springframework.context.ApplicationEventPublisher;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.event.annotation.Publisher;
import umonaz.omnibus.event.common.Event;

@Publisher
@RequiredArgsConstructor
public class EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 스프링부트 단에서 이벤트를 발행한다.
     * @param event
     */
    public void publish(Event event){
        applicationEventPublisher.publishEvent(event);
    }

}
