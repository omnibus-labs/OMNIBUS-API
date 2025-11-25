package com.omnibus.infrastructure.service.door.decoration.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.door.decoration.EditDoorDecorationSerivce;
import com.omnibus.application.door.loader.HandleVariantRelationLoader;
import com.omnibus.core.annotation.UseCase;
import com.omnibus.domain.door.decoration.DoorDecoration;
import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.domain.door.decoration.Paint;
import com.omnibus.domain.door.decoration.Sign;
import com.omnibus.domain.door.decoration.mapper.DoorDecorationMapper;
import com.omnibus.domain.door.decoration.mapper.HandleVariantMapper;
import com.omnibus.domain.door.decoration.variant.HandleVariant;
import com.omnibus.infrastructure.persistence.door.decoration.DoorDecorationRepository;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class EditDoorDecorationUseCase implements EditDoorDecorationSerivce{

    //service - usecase
    private final GetAssetsUseCase getAssetsUseCase;
    private final GetDoorDecorationUseCase getDoorDecorationUseCase;

    //loader - general component
    private final HandleVariantRelationLoader handleVariantRelationLoader; 

    //repository
    private final DoorDecorationRepository doorDecorationRepository;

    //mapper
    private final DoorDecorationMapper doorDecorationMapper;
    private final HandleVariantMapper handleVariantMapper;

    @Override
    @Transactional
    public DoorDecoration patch(UUID doorDecorationId, DoorDecorationPatchRequest doorDecorationPatchRequest) {

        //doorDecorationId 유효성은 컨트롤러단에서 검증
        DoorDecoration instance = getDoorDecorationUseCase.execute( doorDecorationId );
        
        switch( instance ){
            case Paint paint -> doorDecorationMapper.paintPatchMap( paint, doorDecorationPatchRequest ); 
            case Handle handle when doorDecorationPatchRequest.isVariantPresent() -> patch( handle, doorDecorationPatchRequest );
            case Handle handle -> doorDecorationMapper.handlePatchMap( handle, doorDecorationPatchRequest );
            case Sign sign when doorDecorationPatchRequest.isSignAssetPresent() -> patch( sign, doorDecorationPatchRequest );
            case Sign sign -> doorDecorationMapper.signPatchMap( sign, doorDecorationPatchRequest );
            case DoorDecoration doorDecoration when Objects.nonNull( doorDecorationPatchRequest.previewAssetsId() ) -> patch( doorDecoration , doorDecorationPatchRequest );
            default -> {}
        }

        return instance;
    }

    @Override
    public void delete(UUID id) {
        doorDecorationRepository.deleteById(id);
    }

    private void patch( Sign sign, DoorDecorationPatchRequest dr ){
        sign.assignAsset( getAssetsUseCase.execute(UUID.fromString(dr.signAssetsId())) );
    }

    private void patch(DoorDecoration doorDecoration, DoorDecorationPatchRequest dr){
        doorDecoration.assignImage( getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())) );
    }

    private void patch(Handle handle, DoorDecorationPatchRequest dr){
        List<HandleVariant> existingVariants = handle.getVariants();

        Map<String, HandleVariant> existingById = existingVariants.stream()
                                                                  .collect( Collectors.toMap(handleVariant -> handleVariant.getImage().getId().toString(), Function.identity()) );

        List<VariantRequest> variantRequests = dr.handleVariants().stream()
                                                                  .filter( variantRequest -> {
                                                                      //만약 기존 이미지에 포함되어 있다면
                                                                      final String targetImageId = variantRequest.imageId();
                                                                      if( existingById.containsKey(targetImageId) ){
                                                                          // mapper로 patch 처리
                                                                          handleVariantMapper.patchMap( existingById.get(targetImageId) , variantRequest );
                                                                          // 처리 후 필터링에서 제외
                                                                          return false;
                                                                      }
                                                                      //기존 이미지에 포함되어 있지 않다면, 신규 이미지이므로 필터링에서 포함
                                                                      return true;
                                                                  }).toList();

        handleVariantRelationLoader.apply( variantRequests, handle );
    }


}
