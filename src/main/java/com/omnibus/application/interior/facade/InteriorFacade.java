package com.omnibus.application.interior.facade;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.interior.usecase.GetInteriorUseCase;
import com.omnibus.application.interior.usecase.RegisterOptionForInteriorUseCase;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.interior.Interior;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.Wall;
import com.omnibus.domain.interior.mapper.InteriorMapper;
import com.omnibus.domain.interior.variant.Option;
import com.omnibus.infrastructure.repository.InteriorRepository;
import com.omnibus.presentation.rest.interior.constant.InteriorType;
import com.omnibus.presentation.rest.interior.dto.request.InteriorPatchRequest;
import com.omnibus.presentation.rest.interior.dto.request.InteriorRequest;
import com.omnibus.presentation.rest.interior.dto.request.OptionRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InteriorFacade {

    //service - useCase
    private final GetInteriorUseCase getInteriorUsecase;
    private final GetAssetsUseCase getAssetsUseCase;
    private final RegisterOptionForInteriorUseCase registerOptionForInteriorUseCase;

    // repository
    private final InteriorRepository interiorRepository;

    //others
    private final InteriorMapper interiorMapper;

    @Transactional
    public Interior createInterior(final InteriorRequest interiorRequest){
        
        //기본 이미지 설정
        Interior instance = setDefaultImage(interiorRequest);

        return interiorRepository.save(instance);
    }

    @Transactional
    public Interior patchInterior(final String id,final InteriorPatchRequest interiorPatchRequest){
        Interior instance = getInteriorUsecase.execute(UUID.fromString(id));

        if(Objects.nonNull(interiorPatchRequest.previewAssetsId())){
            //기본 이미지 설정
            instance = setDefaultImage(interiorPatchRequest, instance);
        }
        
        if(instance instanceof Wall wall){
            interiorMapper.wallPatchMap(wall, interiorPatchRequest);
        }
        if(instance instanceof Floor floor){
            interiorMapper.floorPatchMap(floor, interiorPatchRequest);
        }
        if(instance instanceof Prop prop){
            interiorMapper.propPatchMap(prop, interiorPatchRequest);
        }

        return instance;
    }

        //연관관계 설정
    private Interior initalize(final InteriorRequest interiorRequest){
        if(interiorRequest.type().equals(InteriorType.PROP) && Objects.nonNull(interiorRequest.propRequest().variantRequest())){
            Prop prop = (Prop)interiorRequest.toEntity();
            return prop.setRelationShip(interiorRequest.propRequest().variantRequest().toEntity());
        }

        return interiorRequest.toEntity();
    }

    private Interior setDefaultImage(final InteriorRequest interiorRequest){
        //연관관계 설정 interior(prop) - variant 
        Interior instance = initalize(interiorRequest);

        //이미지 조회
        Assets asset = getAssetsUseCase.execute(UUID.fromString(interiorRequest.previewAssetsId()));

        //연관관계 설정
        return instance.setRelationShip(asset);
    }

    private Interior setDefaultImage(final InteriorPatchRequest interiorPatchRequest, final Interior interior){

        //이미지 조회
        Assets asset = getAssetsUseCase.execute(UUID.fromString(interiorPatchRequest.previewAssetsId()));

        //연관관계 설정
        return interior.setRelationShip(asset);
    }

    public Interior findInterior(final String id){
        return getInteriorUsecase.execute(UUID.fromString(id));
    }

    public List<Interior> findInteriors(){
        return getInteriorUsecase.execute();
    }

    public Interior createOptionForInterior(final String interiorId, final OptionRequest optionRequest){
        return registerOptionForInteriorUseCase.execute(UUID.fromString(interiorId), optionRequest);
    }

}
