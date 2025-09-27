package com.omnibus.web.rest.door.dto.response;

import java.util.List;

import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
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

    private final String profileImageUrl;

    private final Boolean isInyeon;

    private final CurrentDecorationResponse currentPaint;

    private final CurrentDecorationResponse currentHandle;

    private final Integer eraserCount;

    private final List<CurrentDecorationResponse> currentSigns;
    
    public static MyDoorResponse of(final Door door, final List<RetrievedCurrentSign> retrievedCurrentSigns){
            return MyDoorResponse.builder()
                                 .userName(door.getUser().getName())
                                 .userCode(door.getUser().getUserCode())
                                 .isInyeon(door.getIsInyeon())
                                 .currentPaint(CurrentDecorationResponse.of( (CurrentPaint) door.getCurrentDoorDecoration()))
                                 .currentHandle(CurrentDecorationResponse.of( (CurrentHandle) door.getCurrentDoorDecoration()))
                                 .currentSigns(CurrentDecorationResponse.of(retrievedCurrentSigns))
                                 .build();
    }
}
