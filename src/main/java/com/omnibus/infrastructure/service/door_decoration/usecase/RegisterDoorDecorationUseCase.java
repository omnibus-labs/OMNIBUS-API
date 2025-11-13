package com.omnibus.infrastructure.service.door_decoration.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.door_decoration.RegisterDoorDecorationService;
import com.omnibus.core.annotation.UseCase;
import com.omnibus.core.door_decoration.DoorDecorationProvider;
import com.omnibus.core.lang.When;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.door_decoration.variant.HandleVariant;
import com.omnibus.infrastructure.repository.door_decoration.DoorDecorationRepository;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.VariantRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@UseCase
@RequiredArgsConstructor
public class RegisterDoorDecorationUseCase implements RegisterDoorDecorationService{
    
    //service - usecase
    private final GetAssetsUseCase getAssetsUseCase;

    private final DoorDecorationRepository doorDecorationRepository;
    
    /**
     * {@snippet class="com.omnibus.infrastructure.impl.service.door_decoration.usecase.RegisterDoorDecorationUseCase" region="ammend-line"}
     * 잘못된 개발 방식으로 인해 2025.11.06 이후로 수정 예정입니다.
     */
    @Override
    @Transactional
    @Deprecated(since = "2025.11.06")
    public DoorDecoration execute(DoorDecorationRequest doorDecorationRequest) {

        // previewAssetsId 입력 유효성은 컨트롤러단에서 검증
        Assets previewImage = getAssetsUseCase.execute(UUID.fromString(doorDecorationRequest.previewAssetsId()));

        DoorDecoration instance = doorDecorationRequest.toEntity();

        When.of(doorDecorationRequest)
        .when((dr) -> dr.isHandleRequestWithVariantPresent() && instance instanceof Handle, (dr) ->{
            //@start region="ammend-line"
            Handle handle = (Handle)instance;

            List<VariantRequest> variantRequests = dr.handleRequest().variants();

            List<Assets> images = getAssetsUseCase.execute(DoorDecorationProvider.convertToUuidList(variantRequests));

            Map<String, Assets> byImageId = images.stream()
                                                .collect(Collectors.toMap(image-> image.getId().toString(), Function.identity()));

            List<HandleVariant> variants = variantRequests.stream()
                                                    .map(variantRequest -> HandleVariant.builder()
                                                                                  .image(byImageId.get(variantRequest.imageId()))
                                                                                  .slot(variantRequest.slot())
                                                                                  .build()
                                                        ).toList();
            
            handle.setRelationShip(variants);

            //@end
        })
        .when((dr) -> dr.isSignRequestWithAssetPresent(), (dr) -> {
            Sign sign = (Sign)instance;
            sign.setAsset(getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())));
        });
    
        instance.setImage(previewImage);

        return doorDecorationRepository.save(instance);
    }

}
