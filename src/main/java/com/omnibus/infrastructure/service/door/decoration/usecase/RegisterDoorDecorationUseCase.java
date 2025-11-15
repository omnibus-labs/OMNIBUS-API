package com.omnibus.infrastructure.service.door.decoration.usecase;

import java.util.List;
import java.util.UUID;
import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.door.decoration.RegisterDoorDecorationService;
import com.omnibus.application.door.loader.HandleVariantRelationLoader;
import com.omnibus.core.annotation.UseCase;
import com.omnibus.core.lang.When;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door.decoration.DoorDecoration;
import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.domain.door.decoration.Sign;
import com.omnibus.infrastructure.persistence.door.decoration.DoorDecorationRepository;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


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
    public DoorDecoration execute(DoorDecorationRequest doorDecorationRequest) {

        // previewAssetsId 입력 유효성은 컨트롤러단에서 검증
        Assets previewImage = getAssetsUseCase.execute(UUID.fromString(doorDecorationRequest.previewAssetsId()));

        DoorDecoration instance = doorDecorationRequest.toEntity();

        When.of(doorDecorationRequest)
        .when((dr) -> dr.isHandleRequestWithVariantPresent() && instance instanceof Handle, (dr) ->{
            Handle handle = (Handle)instance;

            List<VariantRequest> variantRequests = dr.handleRequest().handleVariants();

            handleVariantRelationLoader.apply(variantRequests, handle);

        })
        .when((dr) -> dr.isSignRequestWithAssetPresent(), (dr) -> {
            Sign sign = (Sign)instance;
            sign.setAsset(getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())));
        });
    
        instance.setImage(previewImage);

        return doorDecorationRepository.save(instance);
    }

}
