package umonaz.omnibus.door.usecase;

import java.util.List;
import java.util.UUID;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.assets.usecase.GetAssetsUseCase;
import umonaz.omnibus.common.annotation.UseCase;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationCommand;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;
import umonaz.omnibus.door.rdb.service.decoration.RegisterDoorDecorationService;
import umonaz.omnibus.door.rdb.service.loader.HandleVariantRelationLoader;
import umonaz.omnibus.door.repository.DoorDecorationRepository;


@UseCase
@RequiredArgsConstructor
public class RegisterDoorDecorationUseCase implements RegisterDoorDecorationService{
    
    //service - usecase
    private final GetAssetsUseCase getAssetsUseCase;

    //loader - general component
    private final HandleVariantRelationLoader handleVariantRelationLoader;
    
    //repository
    private final DoorDecorationRepository doorDecorationRepository;

    @Override
    @Transactional
    public DoorDecoration execute(DoorDecorationCommand doorDecorationCommand) {

        // previewAssetsId 입력 유효성은 컨트롤러단에서 검증
        Assets previewImage = getAssetsUseCase.execute(UUID.fromString(doorDecorationCommand.previewAssetsId()));

        DoorDecoration instance = doorDecorationCommand.toEntity().assignImage(previewImage);

        switch( instance ){
            case Handle handle when doorDecorationCommand.isHandleCommandWithVariantPresent() -> patch(handle, doorDecorationCommand);
            case Sign sign when doorDecorationCommand.isSignCommandWithAssetPresent() -> patch(sign, doorDecorationCommand);
            default -> { }
        };

        return doorDecorationRepository.save(instance);
    }

    private void patch(Handle handle, DoorDecorationCommand dr){
        List<VariantParam> variantCommands = dr.handleCommand().handleVariants();

        handleVariantRelationLoader.apply( variantCommands, handle );
    }

    private void patch(Sign sign, DoorDecorationCommand dr){
        sign.assignAsset( getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())) );
    }

}
