package com.omnibus.presentation.rest.door.dto.response;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door.Door;
import com.omnibus.infrastructure.serializer.NullToEmptyListSerializer;
import com.omnibus.presentation.rest.doodles.dto.DoodlesResponse;
import com.omnibus.presentation.rest.postits.dto.response.PostitsResponse;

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

    private final CurrentPaintResponse currentPaint;

    private final CurrentHandleResponse currentHandle;

    private final Integer eraserCount;

    @JsonProperty("signs")
    private final List<CurrentSignResponse> currentSigns;
    
    @JsonProperty("postits")
    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final List<PostitsResponse> postitsResponses;

    @JsonProperty("doodles")
    @JsonSerialize(nullsUsing = NullToEmptyListSerializer.class)
    private final List<DoodlesResponse> doodlesResponses;

    public static DoorResponse ofMy(final Door door){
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
                                 CurrentHandleResponse.of(door.getCurrentDoorDecoration().getPaint(),door.getCurrentDoorDecoration().getHandle(), door.getCurrentDoorDecoration().getCurrentHandleSettings()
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
                                 .doodlesResponses(
                                    Objects.nonNull(door.getDoodles())?
                                    door.getDoodles().stream().map(DoodlesResponse::of).toList()
                                    :Collections.emptyList()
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
