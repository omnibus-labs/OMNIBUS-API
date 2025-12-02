package umonaz.omnibus.timeline.rdb.command;

import java.util.Set;

import lombok.Builder;

@Builder
public record TimeLineFavoriteCommand(
    
    Set<String> orderedTimeLineIds
) {
    
    public TimeLineOrderCommand toTimeLineOrderCommand(){
        return TimeLineOrderCommand.builder()
                                   .orderedTimeLineIds(orderedTimeLineIds)
                                   .build();
    }
} 

