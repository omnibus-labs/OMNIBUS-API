package com.omnibus.presentation.rest.interior.dto.response;

import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.interior.Interior;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.Wall;
import com.omnibus.infrastructure.exception.InternalServerErrorException;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@RequiredArgsConstructor
@SuperBuilder(toBuilder = true)
public abstract class InteriorResponse {

    private final String id;

    private final String name;

    private final Boolean isPaid;
    
    private final String imageUrl;

    private final Integer price;

    public static InteriorResponse of(final Interior interior){
        if(interior instanceof Wall wall){
            return WallResponse.of(wall);
        }
        else if(interior instanceof Floor floor){
            return FloorResponse.of(floor);
        }
        else if(interior instanceof Prop prop){
            return PropResponse.of(prop);
        }
        else{
            throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [record response dto]");
        }
    }

}
