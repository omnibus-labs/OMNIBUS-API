package umonaz.omnibus.door.loader;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.decoration.domain.command.param.VariantParam;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.decoration.port.out.HandleVariantRelationLoader;

@Component
@RequiredArgsConstructor
public class DefaultHandleVariantRelationLoader implements HandleVariantRelationLoader{

    //service - usecase
    private final GetAssetUseCase getAssetsUseCase;

    @Override
    public void apply(List<VariantParam> variantParams, Handle handle){
        
        List<Asset> images = getAssetsUseCase.execute(convertToUuidList(variantParams));

        Map<String, Asset> byId = images.stream()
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
