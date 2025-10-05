package com.omnibus.web.rest.door.dto.response;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.serializer.NullToEmptyListSerializer;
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

    private final String profileImageUrl;

    private final Boolean isInyeon;

    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final CurrentPaintResponse currentPaint;

    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final CurrentHandleResponse currentHandle;

    private final Integer eraserCount;

    @JsonProperty("signs")
    private final List<CurrentSignResponse> currentSigns;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("postits")
    private final List<PostitsResponse> postitsResponses;

    public static DoorResponse ofIncludePostits(final Door door){
            return DoorResponse.builder()
                                 .doorId(door.getId())
                                 .userName(door.getUser().getName())
                                 .userCode(door.getUser().getUserCode())
                                 .isInyeon(door.getIsInyeon())
                                 .eraserCount(door.getEraserCount())
                                 .currentPaint(Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getCurrentPaintSettings())? CurrentPaintResponse.of(
                                    door.getCurrentDoorDecoration().getPaint(),
                                    door.getCurrentDoorDecoration().getCurrentPaintSettings()
                                ): null)
                                 .currentHandle(
                                 Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getCurrentHandleSettings())?   
                                 CurrentHandleResponse.of(door.getCurrentDoorDecoration().getHandle(), door.getCurrentDoorDecoration().getCurrentHandleSettings()
                                 ): null)
                                 .currentSigns(
                                    Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getSigns())?
                                    CurrentSignResponse.of(door.getCurrentDoorDecoration().getSigns()):
                                    Collections.emptyList()
                                    )
                                 .postitsResponses(
                                    Objects.nonNull(door.getPostits())? 
                                    door.getPostits().stream().map(postit -> PostitsResponse.of(postit)).toList()
                                    : Collections.emptyList()
                                 )
                                 .build();
    }

    public static DoorResponse of(final Door door){
            return DoorResponse.builder()
                                 .doorId(door.getId())
                                 .userName(door.getUser().getName())
                                 .userCode(door.getUser().getUserCode())
                                 .isInyeon(door.getIsInyeon())
                                 .eraserCount(door.getEraserCount())
                                 .currentPaint(Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getCurrentPaintSettings())? CurrentPaintResponse.of(
                                    door.getCurrentDoorDecoration().getPaint(),
                                    door.getCurrentDoorDecoration().getCurrentPaintSettings()
                                ): null)
                                 .currentHandle(
                                 Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getCurrentHandleSettings())?   
                                 CurrentHandleResponse.of(door.getCurrentDoorDecoration().getHandle(), door.getCurrentDoorDecoration().getCurrentHandleSettings()
                                 ): null)
                                 .currentSigns(
                                    Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getSigns())?
                                    CurrentSignResponse.of(door.getCurrentDoorDecoration().getSigns()):
                                    Collections.emptyList()
                                    )
                                 .build();
   }
}
