package com.omnibus.web.rest.door.dto.response;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.serializer.NullToEmptyListSerializer;
import com.omnibus.web.rest.door.dto.nested.response.CurrentDecorationResponse;
import com.omnibus.web.rest.postits.dto.response.PostitsResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public final class DoorResponse {

    private final UUID doorId;

    private final String userName;

    private final String userCode;

    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final String profileImageUrl;

    private final Boolean isInyeon;

    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final CurrentDecorationResponse currentPaint;

    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final CurrentDecorationResponse currentHandle;

    private final Integer eraserCount;

    private final List<CurrentDecorationResponse> currentSigns;
    
    private final List<PostitsResponse> postitsResponses;

    public static DoorResponse of(final Door door){

            return DoorResponse.builder()
                                 .doorId(door.getId())
                                 .userName(door.getUser().getName())
                                 .userCode(door.getUser().getUserCode())
                                 .isInyeon(door.getIsInyeon())
                                 .eraserCount(door.getEraserCount())
                                 .currentPaint(Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getCurrentPaintSettings())? CurrentDecorationResponse.of(
                                    door.getCurrentDoorDecoration().getPaint(),
                                    door.getCurrentDoorDecoration().getCurrentPaintSettings()
                                ): null)
                                 .currentHandle(
                                 Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getCurrentHandleSettings())?   
                                 CurrentDecorationResponse.of(door.getCurrentDoorDecoration().getHandle(), door.getCurrentDoorDecoration().getCurrentHandleSettings()
                                 ): null)
                                 .currentSigns(
                                    Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getSigns())?
                                    CurrentDecorationResponse.of(door.getCurrentDoorDecoration().getSigns()):
                                    Collections.emptyList()
                                    )
                                 .postitsResponses(
                                    Objects.nonNull(door.getPostits())? 
                                    door.getPostits().stream().map(postit -> PostitsResponse.of(postit)).toList()
                                    : Collections.emptyList()
                                 )
                                 .build();
    }
}
