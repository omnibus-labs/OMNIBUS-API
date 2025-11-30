package umonaz.omnibus.timeline.rdb.command;

import java.util.Set;

public record TimeLineFavoriteCommand(
    
    Set<String> orderedTimeLineIds
) {
    
    public TimeLineOrderCommand toTimeLineOrderRequest(){
        return TimeLineOrderCommand.builder()
                                   .orderedTimeLineIds(orderedTimeLineIds)
                                   .build();
    }
} 

