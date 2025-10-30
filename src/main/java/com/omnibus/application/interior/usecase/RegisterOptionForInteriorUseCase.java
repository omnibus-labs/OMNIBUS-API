package com.omnibus.application.interior.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.domain.interior.Interior;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.variant.Option;
import com.omnibus.domain.interior.variant.OptionId;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.repository.InteriorRepository;
import com.omnibus.presentation.rest.interior.dto.request.OptionRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegisterOptionForInteriorUseCase {

    //service - useCase
    private final GetAssetsUseCase getAssetsUseCase;

    // repository
    private final InteriorRepository interiorRepository;

    /**
     * 특정 문 꾸미기 아이템에 옵션을 등록합니다.
     * @param interiorId
     * @param optionRequest
     * @return Option
     */
    @Transactional
    public Interior execute(UUID interiorId, OptionRequest optionRequest){

        Interior interior = interiorRepository.findById(interiorId)
                                              .orElseThrow(() -> new IllegalArgumentException("등록된 문 꾸미기 아이템이 아닙니다."));
        
        if(interior instanceof Prop prop){
            Option option = Option.builder()
                                  .name(optionRequest.name())
                                  .isPaid(optionRequest.isPaid())
                                  .price(optionRequest.price())
                                  .build();

            return prop.setRelationShip(getAssetsUseCase.execute(UUID.fromString(optionRequest.previewAssetsId())),option);
        }

        throw new BadRequestException("해당 문 꾸미기 아이템은 옵션이 없습니다.");
        
    }
}
