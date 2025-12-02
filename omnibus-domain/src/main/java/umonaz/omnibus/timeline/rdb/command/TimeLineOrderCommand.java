package umonaz.omnibus.timeline.rdb.command;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.Builder;

@Builder
public record TimeLineOrderCommand(

    LocalDate date,

    Set<String> orderedTimeLineIds
) {

    public List<UUID> getUUIDTimeLineIds(){
        return orderedTimeLineIds.stream()
                                 .map(UUID::fromString)
                                 .collect(Collectors.toList());
    } 

    public String getDate(){
        
        if(Objects.isNull(date)){
            return null;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return date.format(formatter);
    }
}
