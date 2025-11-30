package umonaz.omnibus.timeline.rdb.command;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;


@Builder
public record TimeLineCommand(
    
    LocalDate date,

    String keyword,

    String content,

    Boolean isFavorite,

    Set<String> assets
) {

    public String getDate(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return date.format(formatter);
    }

    public TimeLine toEntity(final Long order){
        return TimeLine.builder()
                       .date(getDate())
                       .content(content)
                       .keyword(keyword)
                        .order(order)
                       .isFavorite(Objects.isNull(isFavorite)? false : isFavorite)                                                                                                                                                               
                       .build();
    }

}