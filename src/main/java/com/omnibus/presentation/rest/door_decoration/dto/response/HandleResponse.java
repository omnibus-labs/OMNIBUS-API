package com.omnibus.presentation.rest.door_decoration.dto.response;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.presentation.rest.door_decoration.dto.response.nested.DoorDecorationResponse;
import com.omnibus.presentation.rest.door_decoration.dto.response.nested.PositionResponse;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
public final class HandleResponse extends DoorDecorationResponse{

    private final PositionResponse position;

    private final Map<String, String> variants;

    private final Map<String, Double> size;

    private final Map<String, Double> uiProperties;

    public static HandleResponse of(final Handle handle){
                return HandleResponse.builder()
                            //common
                            .id(handle.getId())
                            .name(handle.getName())
                            .imageUrl(Objects.isNull(handle.getImage())? Optional.empty(): Optional.of(handle.getImage().getFullUrl()))
                            .isPaid(handle.getIsPaid())
                            .price(handle.getPrice())
                            //common
                            .position(Objects.isNull(handle.getPosition())? null : PositionResponse.of(handle.getPosition()))
                            .variants(
                                Objects.isNull(handle.getVariants())?
                                Collections.emptyMap():
                                handle.getVariants().keySet()
                                                    .stream()
                                                    .collect(
                                                        Collectors.toMap(
                                                            key -> key,
                                                            key -> handle.getVariants().get(key).getFullUrl()))
                            )
                            .size(handle.getSize())
                            .uiProperties(handle.getUiProperties())
                            .build();

    }
}
