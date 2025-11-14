package com.omnibus.infrastructure.service.door_decoration.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.door.decoration.EditDoorDecorationSerivce;
import com.omnibus.core.annotation.UseCase;
import com.omnibus.core.lang.When;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door.decoration.DoorDecoration;
import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.domain.door.decoration.Paint;
import com.omnibus.domain.door.decoration.Sign;
import com.omnibus.domain.door.decoration.mapper.DoorDecorationMapper;
import com.omnibus.infrastructure.exception.InternalServerErrorException;
import com.omnibus.infrastructure.persistence.door.decoration.DoorDecorationRepository;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;

import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class EditDoorDecorationUseCase implements EditDoorDecorationSerivce{

    //service - usecase
    private final GetAssetsUseCase getAssetsUseCase;
    private final GetDoorDecorationUseCase getDoorDecorationUseCase;

    //repository
    private final DoorDecorationRepository doorDecorationRepository;

    //mapper
    private final DoorDecorationMapper doorDecorationMapper;

    /**
     * {@snippet class="com.omnibus.infrastructure.impl.service.door_decoration.usecase.RegisterDoorDecorationUseCase" region="ammend-line"}
     * 잘못된 개발 방식으로 인해 2025.11.06 이후로 수정 예정입니다.
     */

    @Override
    @Transactional
    @Deprecated(since = "2025.11.06")
    public DoorDecoration patch(UUID doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest) {

        //doorDecorationId 유효성은 컨트롤러단에서 검증
        DoorDecoration instance = getDoorDecorationUseCase.execute(doorDecorationId);
        
        When.of(doorDecorationRequest)
        .when((dr) -> dr.isAssetPresent(), (dr) -> {
            instance.setImage(getAssetsUseCase.execute(UUID.fromString(dr.previewAssetsId())));
        })
        .when((dr) -> (instance instanceof Paint), (dr) -> {
            Paint paint = (Paint)instance;
            doorDecorationMapper.paintPatchMap(paint, doorDecorationRequest);
        })
        .when((dr) -> (instance instanceof Handle) && (dr.isVariantPresent()) , (dr) -> {
            //@start region="ammend-line"
            // Handle handle = (Handle)instance;
            // List<Assets> images = getAssetsUseCase.execute(dr.variants().values().stream().map(UUID::fromString).collect(Collectors.toSet()));

            // List<String> resultImageIds = images.stream().map(asset -> asset.getId().toString()).collect(Collectors.toList());

            // Map<String,Assets> variants = dr.variants()
            //                                 .entrySet()
            //                                 .stream()
            //                                 .filter(entry -> resultImageIds.contains(entry.getValue()))
            //                                 .collect(Collectors.toMap(
            //                                  entry -> entry.getKey(),
            //                                  entry -> images.stream()
            //                                                 .filter(asset -> asset.getId().toString().equals(entry.getValue()))
            //                                                 .findFirst()
            //                                                 .orElseThrow(() -> new InternalServerErrorException("전산 오류가 발생했어요."))));
            
            // handle.getVariants().clear();
            //@end

            // doorDecorationMapper.handlePatchMap(handle, doorDecorationRequest);
        })
        .when((dr) -> (instance instanceof Sign) && dr.isSignAssetPresent(), (dr) -> {
            Sign sign = (Sign)instance;
            sign.setAsset(getAssetsUseCase.execute(UUID.fromString(dr.signAssetsId())));

            doorDecorationMapper.signPatchMap(sign, doorDecorationRequest);
        });

        return instance;
    }

    @Override
    public void delete(UUID id) {
        doorDecorationRepository.deleteById(id);
    }


}
