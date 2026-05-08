package umonaz.omnibus.api.timeline.request;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.api.common.annotation.ExistTimeLines;
import umonaz.omnibus.timeline.rdb.command.TimeLineOrderCommand;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record TimeLineOrderRequest(
        @JsonFormat(pattern = "yyyy-MM-dd")
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                LocalDate date,
        @JsonDeserialize(as = LinkedHashSet.class)
                @ExistTimeLines(message = "값이 단일이거나, 해당 ID가 존재하지 않습니다", groups = Update.class)
                @NotEmpty(message = "값이 빈 값입니다.", groups = Update.class)
                @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class) @ValidUUID
                Set<String> orderedTimeLineIds) {

    @JsonIgnore
    public TimeLineOrderCommand toCommand() {
        return TimeLineOrderCommand.builder()
                .date(date)
                .orderedTimeLineIds(orderedTimeLineIds)
                .build();
    }
}
