package umonaz.omnibus.door.loader;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.assets.usecase.GetAssetsUseCase;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;
import umonaz.omnibus.door.rdb.service.loader.HandleVariantRelationLoader;

@Component
@RequiredArgsConstructor
public class DefaultHandleVariantRelationLoader implements HandleVariantRelationLoader{

    //service - usecase
    private final GetAssetsUseCase getAssetsUseCase;

    @Override
    public void apply(List<VariantParam> variantParams, Handle handle){
        
        List<Assets> images = getAssetsUseCase.execute(convertToUuidList(variantParams));

        Map<String, Assets> byId = images.stream()
                                         .collect(Collectors.toMap(image -> image.getId().toString(), Function.identity()));
        
        variantParams.forEach(variantParam -> HandleVariant.builder()
                                                           .slot(variantParam.slot())
                                                           .build()
                                                           .assignImage(byId.get(variantParam.imageId()))
                                                           .attachHandle(handle));
        
    }

    private List<UUID> convertToUuidList( final List<VariantParam> variantParams ){
        return variantParams.stream()
                              .map(variantParam -> UUID.fromString(variantParam.imageId()))
                              .collect(Collectors.toList());
    } 
}
