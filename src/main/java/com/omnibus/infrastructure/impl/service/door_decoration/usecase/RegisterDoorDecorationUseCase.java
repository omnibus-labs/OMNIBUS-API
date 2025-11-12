package com.omnibus.infrastructure.impl.service.door_decoration.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.door_decoration.RegisterDoorDecorationService;
import com.omnibus.core.annotation.UseCase;
import com.omnibus.core.lang.When;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.infrastructure.exception.InternalServerErrorException;
import com.omnibus.infrastructure.repository.DoorDecorationRepository;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;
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
        Assets image = getAssetsUseCase.execute(UUID.fromString(doorDecorationRequest.previewAssetsId()));

        DoorDecoration instance = doorDecorationRequest.toEntity();

        When.of(doorDecorationRequest)
        .when((dr) -> dr.isHandleRequestWithVariantPresent() && instance instanceof Handle, (dr) ->{

            //@start region="ammend-line"
            Handle handle = (Handle)instance;
            List<Assets> images = getAssetsUseCase.execute(dr.handleRequest().variants().values().stream().map(UUID::fromString).collect(Collectors.toSet()));

            List<String> resultImageIds = images.stream().map(asset -> asset.getId().toString()).collect(Collectors.toList());

            Map<String,Assets> variants = dr.handleRequest().variants()
                                                            .entrySet()
                                                            .stream()
                                                            .filter(entry -> resultImageIds.contains(entry.getValue()))
                                                            .collect(Collectors.toMap(
                                                             entry -> entry.getKey(),
                                                             entry -> images.stream()
                                                                            .filter(asset -> asset.getId().toString().equals(entry.getValue()))
                                                                            .findFirst()
                                                                            .orElseThrow(() -> new InternalServerErrorException("전산 오류가 발생했어요."))));
            
            handle.getVariants().clear();
            handle.setVariants(variants);

            //@end
        })
        .when((dr) -> dr.isSignRequestWithAssetPresent(), (dr) -> {
            Sign sign = (Sign)instance;
            sign.setAsset(getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())));
        });
    
        instance.setImage(image);

        return doorDecorationRepository.save(instance);
    }

}
