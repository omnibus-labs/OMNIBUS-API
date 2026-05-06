package umonaz.omnibus.interior.usecase;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.interior.exception.InteriorNotFoundException;
import umonaz.omnibus.interior.exception.InteriorUnSupportedOptionException;
import umonaz.omnibus.interior.rdb.command.param.OptionCommand;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.interior.repository.InteriorRepository;

@Service
@RequiredArgsConstructor
public class RegisterOptionForInteriorUseCase {

    //service - useCase
    private final GetAssetUseCase getAssetsUseCase;

    // repository
    private final InteriorRepository interiorRepository;

    /**
     * 특정 문 꾸미기 아이템에 옵션을 등록합니다.
     * @param interiorId
     * @param optionRequest
     * @return Option
     */
    @Transactional
    public Interior execute(UUID interiorId, OptionCommand optionRequest){

        Interior interior = interiorRepository.findById(interiorId)
                                              .orElseThrow(InteriorNotFoundException::new);
        
        if(interior instanceof Prop prop){
            Option option = Option.builder()
                                  .name(optionRequest.name())
                                  .isPaid(optionRequest.isPaid())
                                  .price(optionRequest.price())
                                  .build();

            return prop.setRelationShip(getAssetsUseCase.execute(UUID.fromString(optionRequest.previewAssetsId())),option);
        }

        throw new InteriorUnSupportedOptionException();
    }
}
