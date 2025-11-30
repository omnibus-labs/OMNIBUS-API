package umonaz.omnibus.timeline.request;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record TimeLineRequest(
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    LocalDate date,

    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String keyword,

    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String content,

    Boolean isFavorite,

    @JsonProperty("assetIds")
    @JsonDeserialize(as = LinkedHashSet.class)  //순서 보장
    @VDUD
    Set<String> assets
) {

    @JsonIgnore
    public TimeLineCommand toCommand(){
        return TimeLineCommand.builder()
                              .date(date)
                              .keyword(keyword)
                              .content(content)
                              .isFavorite(isFavorite)
                              .assets(assets)
                              .build();
    }

}