package com.omnibus.presentation.rest.timeline.dto.response;

import java.util.List;
import java.util.stream.Collectors;

import com.omnibus.core.TimeProvider;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.timeline.TimeLine;
import com.omnibus.presentation.rest.assets.dto.AssetsResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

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
                                .createdAt(TimeProvider.getHangulDate(((BasicTime)timeline).getCreatedAt()))
                                .updatedAt(TimeProvider.getHangulDate(((BasicTime)timeline).getUpdatedAt()))
                                .build();
    }
}
