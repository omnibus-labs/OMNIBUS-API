package umonaz.omnibus.api.timeline.request;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record TimeLineRequest(
        @JsonFormat(pattern = "yyyy-MM-dd")
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                LocalDate date,
        @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String keyword,
        @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String content,
        Boolean isFavorite,
        /**
         * 이야기에 붙일 이미지. 값이 있을 때만 형식을 본다.
         *
         * <p>그룹을 적지 않은 제약은 {@code Default} 그룹에만 속한다. 이 컨트롤러는 {@code @Validated(Create.class)} ·
         * {@code @Validated(Update.class)} · {@code @Validated(Patch.class)} 로만 검증하므로, 그룹이 없던 동안 이 제약은 한 번도
         * 실행되지 않았다. 형식이 아닌 아이디가 그대로 {@code UUID.fromString} 까지 흘러가 400 이 아니라 500 이 됐다.
         */
        @JsonProperty("assetIds")
                @JsonDeserialize(as = LinkedHashSet.class) // 순서 보장
                @ValidUUID(groups = {Create.class, Update.class, Patch.class})
                Set<String> assets) {

    @JsonIgnore
    public TimeLineCommand toCommand() {
        return TimeLineCommand.builder()
                .date(date)
                .keyword(keyword)
                .content(content)
                .isFavorite(isFavorite)
                .assets(assets)
                .build();
    }
}
