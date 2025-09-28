package com.omnibus.web.rest.door.dto.response;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.infra.serializer.NullToEmptyListSerializer;
import com.omnibus.web.rest.door.dto.RetrievedCurrentSign;
import com.omnibus.web.rest.door.dto.nested.response.CurrentDecorationResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public final class MyDoorResponse {
    private final String userName;

    private final String userCode;

    @JsonSerialize(using = NullToEmptyListSerializer.class)
    private final String profileImageUrl;

    private final Boolean isInyeon;

    @JsonSerialize(using = NullToEmptyListSerializer.class)
    private final CurrentDecorationResponse currentPaint;

    @JsonSerialize(using = NullToEmptyListSerializer.class)
    private final CurrentDecorationResponse currentHandle;

    private final Integer eraserCount;

    private final List<CurrentDecorationResponse> currentSigns;
    
    public static MyDoorResponse of(final Door door, final List<RetrievedCurrentSign> retrievedCurrentSigns){
        final var deco = door.getCurrentDoorDecoration();

        final CurrentPaint paint  = (deco instanceof CurrentPaint p) ? p : null;
        final CurrentHandle handle = (deco instanceof CurrentHandle h) ? h : null;

            return MyDoorResponse.builder()
                                 .userName(door.getUser().getName())
                                 .userCode(door.getUser().getUserCode())
                                 .isInyeon(door.getIsInyeon())
                                 .currentPaint(CurrentDecorationResponse.of(paint))
                                 .currentHandle(CurrentDecorationResponse.of(handle))
                                 .currentSigns(CurrentDecorationResponse.of(retrievedCurrentSigns))
                                 .build();
    }
}
