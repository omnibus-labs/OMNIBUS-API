package umonaz.omnibus.api.timeline.response;

import java.util.List;
import java.util.stream.Collectors;


import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.assets.response.AssetsResponse;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.utils.HangulGenerator;

@Getter
@RequiredArgsConstructor
@Builder
public final class TimeLineResponse {
    private final String id;
    private final String date;
    private final String keyword;
    private final String content;
    private final List<AssetsResponse> assets;
    private final Long order;
    private final String createdAt;
    private final String updatedAt;
    private final Boolean isFavorite;

    public static TimeLineResponse of(final TimeLine timeline){
        return TimeLineResponse.builder()
                               .id(timeline.getId().toString())
                               .date(timeline.getDate())
                               .keyword(timeline.getKeyword())
                               .content(timeline.getContent())
                               .assets(
                                    timeline.getAssets()
                                    .stream()
                                    .map(AssetsResponse::of)
                                    .collect(Collectors.toList())
                                )
                                .order(timeline.getOrder())
                                .isFavorite(timeline.getIsFavorite())
                                .createdAt(HangulGenerator.getHangulDate(((BasicTime)timeline).getCreatedAt()))
                                .updatedAt(HangulGenerator.getHangulDate(((BasicTime)timeline).getUpdatedAt()))
                                .build();
    }
}
