package umonaz.omnibus.timeline.rdb.command;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import lombok.Builder;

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

}