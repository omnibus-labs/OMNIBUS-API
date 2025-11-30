package umonaz.omnibus.door.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.assets.usecase.GetAssetsUseCase;
import umonaz.omnibus.common.annotation.UseCase;
import umonaz.omnibus.door.mapper.DoorDecorationMapper;
import umonaz.omnibus.door.mapper.HandleVariantMapper;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationPatchCommand;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;
import umonaz.omnibus.door.rdb.service.decoration.EditDoorDecorationSerivce;
import umonaz.omnibus.door.rdb.service.loader.HandleVariantRelationLoader;
import umonaz.omnibus.door.repository.DoorDecorationRepository;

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
