package umonaz.omnibus.door.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.decoration.domain.command.DoorDecorationPatchCommand;
import umonaz.omnibus.decoration.domain.command.param.VariantParam;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.decoration.mapper.DoorDecorationMapper;
import umonaz.omnibus.decoration.mapper.HandleVariantMapper;
import umonaz.omnibus.decoration.port.in.EditDoorDecorationSerivce;
import umonaz.omnibus.decoration.port.out.HandleVariantRelationLoader;
import umonaz.omnibus.decoration.repository.DoorDecorationRepository;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class EditDoorDecorationUseCase implements EditDoorDecorationSerivce{

    //service - usecase
    private final GetAssetUseCase getAssetsUseCase;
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
    public DoorDecoration patch(UUID doorDecorationId, DoorDecorationPatchCommand doorDecorationPatchCommand) {

        //doorDecorationId 유효성은 컨트롤러단에서 검증
        DoorDecoration instance = getDoorDecorationUseCase.execute( doorDecorationId );
        
        switch( instance ){
            case Paint paint -> doorDecorationMapper.paintPatchMap( paint, doorDecorationPatchCommand ); 
            case Handle handle when doorDecorationPatchCommand.isVariantPresent() -> patch( handle, doorDecorationPatchCommand );
            case Handle handle -> doorDecorationMapper.handlePatchMap( handle, doorDecorationPatchCommand );
            case Sign sign when doorDecorationPatchCommand.isSignAssetPresent() -> patch( sign, doorDecorationPatchCommand );
            case Sign sign -> doorDecorationMapper.signPatchMap( sign, doorDecorationPatchCommand );
            case DoorDecoration doorDecoration when Objects.nonNull( doorDecorationPatchCommand.previewAssetsId() ) -> patch( doorDecoration , doorDecorationPatchCommand );
            default -> {}
        }

        return instance;
    }

    @Override
    public void delete(UUID id) {
        doorDecorationRepository.deleteById(id);
    }

    private void patch( Sign sign, DoorDecorationPatchCommand dr ){
        sign.assignAsset( getAssetsUseCase.execute(UUID.fromString(dr.signAssetsId())) );
    }

    private void patch(DoorDecoration doorDecoration, DoorDecorationPatchCommand dr){
        doorDecoration.assignImage( getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())) );
    }

    private void patch(Handle handle, DoorDecorationPatchCommand dr){
        List<HandleVariant> existingVariants = handle.getVariants();

        Map<String, HandleVariant> existingById = existingVariants.stream()
                                                                  .collect( Collectors.toMap(handleVariant -> handleVariant.getImage().getId().toString(), Function.identity()) );

        List<VariantParam> variantParams = dr.handleVariants().stream()
                                                                  .filter( variantCommand -> {
                                                                      //만약 기존 이미지에 포함되어 있다면
                                                                      final String targetImageId = variantCommand.imageId();
                                                                      if( existingById.containsKey(targetImageId) ){
                                                                          // mapper로 patch 처리
                                                                          handleVariantMapper.patchMap( existingById.get(targetImageId) , variantCommand );
                                                                          // 처리 후 필터링에서 제외
                                                                          return false;
                                                                      }
                                                                      //기존 이미지에 포함되어 있지 않다면, 신규 이미지이므로 필터링에서 포함
                                                                      return true;
                                                                  }).toList();

        handleVariantRelationLoader.apply( variantParams, handle );
    }


}
