package umonaz.omnibus.api.timeline.request;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.api.common.annotation.ExistTimeLines;
import umonaz.omnibus.timeline.rdb.command.TimeLineFavoriteCommand;
import umonaz.omnibus.validator.ValidUUID;

public record TimeLineFavoriteRequest(
    
    @JsonDeserialize(as = LinkedHashSet.class)
    @ExistTimeLines(message = "값이 단일이거나, 즐겨찾기에 없습니다", groups = Update.class, isFavorite = true)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Update.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class)
    @ValidUUID
    Set<String> orderedTimeLineIds
) {
    
    @JsonIgnore
    public TimeLineFavoriteCommand toCommand(){
        return TimeLineFavoriteCommand.builder()
                                      .orderedTimeLineIds(orderedTimeLineIds)
                                      .build();
    }
} 

