package com.omnibus.web.rest.door.dto;

import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.domain.door_decoration.Sign;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder
@RequiredArgsConstructor
public final class RetrievedCurrentSign {

    private final Sign sign;

    private final CurrentSignSettings currentSignSettings;

}
