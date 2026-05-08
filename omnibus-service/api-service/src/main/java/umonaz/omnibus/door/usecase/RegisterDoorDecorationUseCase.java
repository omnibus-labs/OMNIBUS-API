package umonaz.omnibus.door.usecase;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.decoration.domain.command.DoorDecorationCommand;
import umonaz.omnibus.decoration.domain.command.param.VariantParam;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.port.in.RegisterDoorDecorationService;
import umonaz.omnibus.decoration.port.out.HandleVariantRelationLoader;
import umonaz.omnibus.decoration.repository.DoorDecorationRepository;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class RegisterDoorDecorationUseCase implements RegisterDoorDecorationService {

    // service - usecase
    private final GetAssetUseCase getAssetsUseCase;

    // loader - general component
    private final HandleVariantRelationLoader handleVariantRelationLoader;

    // repository
    private final DoorDecorationRepository doorDecorationRepository;

    @Override
    @Transactional
    public DoorDecoration execute(DoorDecorationCommand doorDecorationCommand) {

        // previewAssetsId 입력 유효성은 컨트롤러단에서 검증
        Asset previewImage = getAssetsUseCase.execute(UUID.fromString(doorDecorationCommand.previewAssetsId()));

        DoorDecoration instance = doorDecorationCommand.toEntity().assignImage(previewImage);

        switch (instance) {
            case Handle handle
            when doorDecorationCommand.isHandleCommandWithVariantPresent() -> patch(handle, doorDecorationCommand);
            case Sign sign
            when doorDecorationCommand.isSignCommandWithAssetPresent() -> patch(sign, doorDecorationCommand);
            default -> {}
        }
        ;

        return doorDecorationRepository.save(instance);
    }

    private void patch(Handle handle, DoorDecorationCommand dr) {
        List<VariantParam> variantCommands = dr.handleCommand().handleVariants();

        handleVariantRelationLoader.apply(variantCommands, handle);
    }

    private void patch(Sign sign, DoorDecorationCommand dr) {
        sign.assignAsset(getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())));
    }
}
